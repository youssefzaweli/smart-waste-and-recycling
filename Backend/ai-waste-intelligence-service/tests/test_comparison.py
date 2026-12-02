import numpy as np

from app.classifier.base import ImageFeatures
from app.services.comparison_service import compare


def features(embedding, waste):
    return ImageFeatures(embedding=np.array(embedding, dtype=float), category_scores={},
                         situation_scores={}, waste_score=waste)


def test_same_place_with_less_waste_is_improved():
    assert compare(features([1, 0], 0.9), features([0.9, 0.1], 0.2))[0] == "IMPROVED"


def test_same_place_with_same_waste_shows_no_improvement():
    assert compare(features([1, 0], 0.8), features([1, 0], 0.8))[0] == "NO_VISIBLE_IMPROVEMENT"


def test_different_places_are_uncertain():
    indicator, similarity = compare(features([1, 0], 0.9), features([0, 1], 0.1))
    assert indicator == "UNCERTAIN"
    assert similarity < 0.5
