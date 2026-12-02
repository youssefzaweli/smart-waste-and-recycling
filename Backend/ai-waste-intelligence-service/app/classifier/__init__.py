"""Intégration du modèle de vision : prompts, classifieur OpenCLIP et classifieur simulé."""
from functools import lru_cache

from app.classifier.base import ImageClassifier
from app.config import get_settings


@lru_cache
def get_classifier() -> ImageClassifier:
    """Choisit le classifieur selon MODEL_BACKEND. Créé une seule fois (le modèle est lourd à charger)."""
    settings = get_settings()
    if settings.model_backend.lower() == "mock":
        from app.classifier.mock_classifier import MockClassifier
        return MockClassifier()
    from app.classifier.clip_classifier import ClipClassifier
    return ClipClassifier(settings.clip_model, settings.clip_pretrained)
