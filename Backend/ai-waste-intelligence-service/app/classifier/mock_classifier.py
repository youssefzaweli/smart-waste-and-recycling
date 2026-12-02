"""
Classifieur SIMULÉ (MODEL_BACKEND=mock) : aucune IA, des réponses déterministes calculées
à partir des pixels. Sert à développer le frontend ou les autres services sans installer PyTorch,
et aux tests automatiques. Ne jamais l'utiliser pour la démonstration finale.
"""
import hashlib

import numpy as np
from PIL import Image

from app.classifier.base import ImageFeatures
from app.classifier.prompts import CATEGORY_PROMPTS, SITUATION_PROMPTS


class MockClassifier:
    model_name = "mock (réponses simulées, pas d'IA)"

    def analyze(self, image: Image.Image) -> ImageFeatures:
        gray = np.asarray(image.convert("L").resize((8, 8)), dtype=np.float64) / 255.0
        embedding = gray.flatten()
        norm = np.linalg.norm(embedding)
        embedding = embedding / norm if norm else embedding

        digest = int(hashlib.sha256(gray.tobytes()).hexdigest(), 16)
        return ImageFeatures(
            embedding=embedding,
            category_scores=self._fake_scores(list(CATEGORY_PROMPTS), digest),
            situation_scores=self._fake_scores(list(SITUATION_PROMPTS), digest // 7),
            waste_score=float(1.0 - gray.mean()),   # image sombre = "sale", image claire = "propre"
        )

    @staticmethod
    def _fake_scores(codes: list[str], seed: int) -> dict[str, float]:
        winner = seed % len(codes)
        top = 0.45 + (seed % 50) / 100.0           # entre 0.45 et 0.94
        rest = (1.0 - top) / (len(codes) - 1)
        return {code: (top if i == winner else rest) for i, code in enumerate(codes)}
