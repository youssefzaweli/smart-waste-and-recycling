"""Ce que l'API renvoie (Pydantic). Les noms en camelCase sont alignés sur les services Java."""
from datetime import datetime
from typing import Any

from pydantic import BaseModel, ConfigDict
from pydantic.alias_generators import to_camel


class ApiModel(BaseModel):
    model_config = ConfigDict(alias_generator=to_camel, populate_by_name=True, from_attributes=True)


class CategoryScore(ApiModel):
    category_code: str
    score: float


class ImageAnalysisResponse(ApiModel):
    id: int
    request_id: int | None
    request_type: str | None
    image_reference: str
    suggested_category_code: str
    situation: str
    recyclable: bool
    confidence_score: float
    top_k: list[CategoryScore]
    needs_human_review: bool
    model_name: str
    analyzed_at: datetime


class AnalyzeResponse(ApiModel):
    """Résultat d'analyse + conseils de tri relayés depuis MS4 (None si MS4 est indisponible)."""
    analysis: ImageAnalysisResponse
    sorting_guidance: dict[str, Any] | None
    note: str


class ComparisonResponse(ApiModel):
    id: int
    volunteer_collection_id: int | None
    before_analysis_id: int
    after_analysis_id: int
    indicator: str
    same_place_similarity: float
    waste_score_before: float
    waste_score_after: float
    analyzed_at: datetime
    note: str = ""


class ModelInfoResponse(ApiModel):
    backend: str
    model_name: str
    review_threshold: float
    categories: list[str]
    situations: list[str]
