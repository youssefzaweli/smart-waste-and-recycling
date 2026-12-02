"""Analyse d'une photo : catégorie suggérée, situation, recyclable, score, revue humaine."""
from PIL import Image
from sqlalchemy.orm import Session

from app.classifier import get_classifier
from app.classifier.base import ImageFeatures
from app.classifier.prompts import RECYCLABLE_CATEGORIES
from app.clients.ms4_client import fetch_guidance
from app.config import get_settings
from app.messaging.publisher import ANALYSIS_COMPLETED_KEY, publish_event
from app.models import ImageAnalysis


def run_model(image: Image.Image) -> ImageFeatures:
    return get_classifier().analyze(image)


def build_analysis(features: ImageFeatures, image_reference: str,
                   request_id: int | None, request_type: str | None) -> ImageAnalysis:
    settings = get_settings()
    ranked = sorted(features.category_scores.items(), key=lambda item: item[1], reverse=True)
    best_code, best_score = ranked[0]
    situation = max(features.situation_scores.items(), key=lambda item: item[1])[0]
    return ImageAnalysis(
        request_id=request_id,
        request_type=request_type,
        image_reference=image_reference,
        suggested_category_code=best_code,
        situation=situation,
        recyclable=best_code in RECYCLABLE_CATEGORIES,
        confidence_score=round(best_score, 4),
        top_k=[{"categoryCode": code, "score": round(score, 4)} for code, score in ranked[:settings.top_k]],
        # Sous le seuil, l'application demande une confirmation humaine (le score n'est pas une probabilité calibrée)
        needs_human_review=best_score < settings.review_threshold,
        model_name=get_classifier().model_name,
    )


def analyze_and_store(db: Session, image: Image.Image, image_reference: str,
                      request_id: int | None, request_type: str | None,
                      with_guidance: bool = True, publish: bool = True) -> tuple[ImageAnalysis, dict | None, ImageFeatures]:
    features = run_model(image)
    analysis = build_analysis(features, image_reference, request_id, request_type)
    db.add(analysis)
    db.commit()
    db.refresh(analysis)

    guidance = None
    if with_guidance:
        guidance = fetch_guidance(analysis.suggested_category_code)
        # MS4 est la référence pour "recyclable" : on corrige si sa réponse diffère
        if guidance and isinstance(guidance.get("category"), dict) and "recyclable" in guidance["category"]:
            if bool(guidance["category"]["recyclable"]) != analysis.recyclable:
                analysis.recyclable = bool(guidance["category"]["recyclable"])
                db.commit()
                db.refresh(analysis)

    if publish and request_id is not None:
        publish_event(ANALYSIS_COMPLETED_KEY, "AiAnalysisCompleted", {
            "analysisId": analysis.id,
            "requestId": analysis.request_id,
            "requestType": analysis.request_type,
            "suggestedCategoryCode": analysis.suggested_category_code,
            "situation": analysis.situation,
            "confidenceScore": analysis.confidence_score,
            "needsHumanReview": analysis.needs_human_review,
        })
    return analysis, guidance, features
