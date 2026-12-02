"""Contrat commun aux classifieurs (OpenCLIP réel ou simulé)."""
from dataclasses import dataclass
from typing import Protocol

import numpy as np
from PIL import Image


@dataclass(frozen=True)
class ImageFeatures:
    """Tout ce que le modèle sait d'une image, calculé en une seule passe."""
    embedding: np.ndarray                 # vecteur normalisé de l'image (pour comparer deux images)
    category_scores: dict[str, float]     # code de catégorie -> score (somme = 1)
    situation_scores: dict[str, float]    # situation -> score (somme = 1)
    waste_score: float                    # 0 = lieu propre, 1 = lieu plein de déchets


class ImageClassifier(Protocol):
    model_name: str

    def analyze(self, image: Image.Image) -> ImageFeatures:
        ...


def cosine_similarity(a: np.ndarray, b: np.ndarray) -> float:
    denominator = float(np.linalg.norm(a) * np.linalg.norm(b))
    if denominator == 0.0:
        return 0.0
    return float(np.dot(a, b) / denominator)


def softmax(values: np.ndarray) -> np.ndarray:
    shifted = values - values.max()
    exp = np.exp(shifted)
    return exp / exp.sum()
