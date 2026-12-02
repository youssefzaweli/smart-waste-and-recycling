"""Tables de MS6 : une analyse d'image, et une comparaison avant / après."""
from datetime import datetime, timezone

from sqlalchemy import JSON, Boolean, DateTime, Float, Integer, String
from sqlalchemy.orm import Mapped, mapped_column

from app.db import Base


def _now() -> datetime:
    return datetime.now(timezone.utc)


class ImageAnalysis(Base):
    __tablename__ = "image_analysis"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    # Référence vers la demande de MS1 (signalement, collecte...) : un identifiant, jamais une jointure
    request_id: Mapped[int | None] = mapped_column(Integer, nullable=True, index=True)
    request_type: Mapped[str | None] = mapped_column(String(40), nullable=True)
    image_reference: Mapped[str] = mapped_column(String(200))
    suggested_category_code: Mapped[str] = mapped_column(String(40))
    situation: Mapped[str] = mapped_column(String(40))
    recyclable: Mapped[bool] = mapped_column(Boolean)
    confidence_score: Mapped[float] = mapped_column(Float)
    top_k: Mapped[list] = mapped_column(JSON)
    needs_human_review: Mapped[bool] = mapped_column(Boolean)
    model_name: Mapped[str] = mapped_column(String(100))
    analyzed_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=_now)


class BeforeAfterComparison(Base):
    __tablename__ = "before_after_comparison"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    volunteer_collection_id: Mapped[int | None] = mapped_column(Integer, nullable=True, index=True)
    before_analysis_id: Mapped[int] = mapped_column(Integer)
    after_analysis_id: Mapped[int] = mapped_column(Integer)
    # IMPROVED, NO_VISIBLE_IMPROVEMENT ou UNCERTAIN : un indice pour l'agent, jamais une preuve
    indicator: Mapped[str] = mapped_column(String(40))
    same_place_similarity: Mapped[float] = mapped_column(Float)
    waste_score_before: Mapped[float] = mapped_column(Float)
    waste_score_after: Mapped[float] = mapped_column(Float)
    analyzed_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=_now)
