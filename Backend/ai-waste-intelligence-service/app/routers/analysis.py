"""API REST de MS6, sous /api/ai (préfixe routé par la Gateway)."""
from fastapi import APIRouter, Depends, File, Form, HTTPException, Query, UploadFile
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.classifier import get_classifier
from app.classifier.prompts import CATEGORY_PROMPTS, SITUATION_PROMPTS
from app.config import get_settings
from app.db import get_db
from app.models import BeforeAfterComparison, ImageAnalysis
from app.schemas import AnalyzeResponse, ComparisonResponse, ImageAnalysisResponse, ModelInfoResponse
from app.services import comparison_service
from app.services.analysis_service import analyze_and_store
from app.services.image_storage import read_image, save_image

router = APIRouter(prefix="/api/ai", tags=["AI Waste Intelligence"])

SUGGESTION_NOTE = ("Suggestion de l'IA, à confirmer ou corriger par l'utilisateur. "
                   "Le score est une similarité, pas une probabilité calibrée.")
COMPARISON_NOTE = "Indice pour l'agent qui valide la collecte volontaire, jamais une preuve."


@router.post("/analyze", response_model=AnalyzeResponse, response_model_by_alias=True,
             summary="Analyser une photo : catégorie suggérée, situation, recyclable, score")
def analyze(file: UploadFile = File(..., description="Photo JPEG, PNG ou WEBP"),
            request_id: int | None = Form(None, alias="requestId", description="Id de la demande dans MS1"),
            request_type: str | None = Form(None, alias="requestType",
                                            description="REPORT, COLLECTION_REQUEST ou VOLUNTEER_COLLECTION"),
            db: Session = Depends(get_db)):
    image, data, extension = read_image(file)
    reference = save_image(data, extension)
    analysis, guidance, _ = analyze_and_store(db, image, reference, request_id, request_type)
    return AnalyzeResponse(analysis=ImageAnalysisResponse.model_validate(analysis),
                           sorting_guidance=guidance, note=SUGGESTION_NOTE)


@router.post("/compare", response_model=ComparisonResponse, response_model_by_alias=True,
             summary="Comparer les photos avant / après d'une collecte volontaire")
def compare_before_after(before: UploadFile = File(...), after: UploadFile = File(...),
                         volunteer_collection_id: int | None = Form(None, alias="volunteerCollectionId"),
                         db: Session = Depends(get_db)):
    before_image, before_data, before_ext = read_image(before)
    after_image, after_data, after_ext = read_image(after)
    before_analysis, _, before_features = analyze_and_store(
        db, before_image, save_image(before_data, before_ext), volunteer_collection_id,
        "VOLUNTEER_COLLECTION_BEFORE", with_guidance=False, publish=False)
    after_analysis, _, after_features = analyze_and_store(
        db, after_image, save_image(after_data, after_ext), volunteer_collection_id,
        "VOLUNTEER_COLLECTION_AFTER", with_guidance=False, publish=False)

    indicator, similarity = comparison_service.compare(before_features, after_features)
    comparison = BeforeAfterComparison(
        volunteer_collection_id=volunteer_collection_id,
        before_analysis_id=before_analysis.id,
        after_analysis_id=after_analysis.id,
        indicator=indicator,
        same_place_similarity=round(similarity, 4),
        waste_score_before=round(before_features.waste_score, 4),
        waste_score_after=round(after_features.waste_score, 4),
    )
    db.add(comparison)
    db.commit()
    db.refresh(comparison)
    return ComparisonResponse.model_validate(comparison).model_copy(update={"note": COMPARISON_NOTE})


@router.get("/analyses/{analysis_id}", response_model=ImageAnalysisResponse, response_model_by_alias=True,
            summary="Consulter une analyse par son identifiant")
def get_analysis(analysis_id: int, db: Session = Depends(get_db)):
    analysis = db.get(ImageAnalysis, analysis_id)
    if analysis is None:
        raise HTTPException(status_code=404, detail=f"Analyse {analysis_id} introuvable")
    return analysis


@router.get("/analyses", response_model=list[ImageAnalysisResponse], response_model_by_alias=True,
            summary="Lister les analyses d'une demande de MS1")
def list_analyses(request_id: int = Query(..., alias="requestId"), db: Session = Depends(get_db)):
    query = select(ImageAnalysis).where(ImageAnalysis.request_id == request_id).order_by(ImageAnalysis.id.desc())
    return db.scalars(query).all()


@router.get("/comparisons/{comparison_id}", response_model=ComparisonResponse, response_model_by_alias=True,
            summary="Consulter une comparaison avant / après")
def get_comparison(comparison_id: int, db: Session = Depends(get_db)):
    comparison = db.get(BeforeAfterComparison, comparison_id)
    if comparison is None:
        raise HTTPException(status_code=404, detail=f"Comparaison {comparison_id} introuvable")
    return ComparisonResponse.model_validate(comparison).model_copy(update={"note": COMPARISON_NOTE})


@router.get("/model", response_model=ModelInfoResponse, response_model_by_alias=True,
            summary="Modèle utilisé, seuil de revue humaine et catégories reconnues")
def model_info():
    settings = get_settings()
    return ModelInfoResponse(backend=settings.model_backend, model_name=get_classifier().model_name,
                             review_threshold=settings.review_threshold,
                             categories=list(CATEGORY_PROMPTS), situations=list(SITUATION_PROMPTS))
