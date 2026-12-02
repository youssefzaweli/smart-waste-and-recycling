"""
Classifieur OpenCLIP exécuté localement (aucune API externe, aucun envoi d'image sur Internet).

Au premier lancement, open_clip télécharge les poids du modèle (~600 Mo pour ViT-B-32),
puis les garde en cache sur le disque.
"""
import logging
import threading

import numpy as np
from PIL import Image

from app.classifier.base import ImageFeatures, softmax
from app.classifier.prompts import CATEGORY_PROMPTS, SITUATION_PROMPTS, WASTE_PRESENCE_PROMPTS

log = logging.getLogger(__name__)

# CLIP compare des similarités cosinus (entre -1 et 1) : on les multiplie par 100
# (comme à l'entraînement de CLIP) avant le softmax pour obtenir des scores qui se départagent.
LOGIT_SCALE = 100.0


class ClipClassifier:

    def __init__(self, model_name: str, pretrained: str):
        self.model_name = f"open_clip:{model_name}/{pretrained}"
        self._name = model_name
        self._pretrained = pretrained
        self._lock = threading.Lock()
        self._loaded = False

    def _load(self) -> None:
        """Chargement paresseux : le modèle n'est chargé qu'à la première image analysée."""
        with self._lock:
            if self._loaded:
                return
            import open_clip
            import torch

            log.info("Chargement du modèle %s (peut prendre une minute la première fois)...", self.model_name)
            self._torch = torch
            self._model, _, self._preprocess = open_clip.create_model_and_transforms(
                self._name, pretrained=self._pretrained)
            self._model.eval()
            self._tokenizer = open_clip.get_tokenizer(self._name)

            # Les phrases ne changent pas : on calcule leurs vecteurs une fois pour toutes
            self._category_codes, self._category_matrix = self._encode_labels(CATEGORY_PROMPTS)
            self._situation_codes, self._situation_matrix = self._encode_labels(SITUATION_PROMPTS)
            self._presence_codes, self._presence_matrix = self._encode_labels(WASTE_PRESENCE_PROMPTS)
            self._loaded = True
            log.info("Modèle prêt")

    def _encode_labels(self, prompts: dict[str, list[str]]) -> tuple[list[str], np.ndarray]:
        codes, vectors = [], []
        with self._torch.no_grad():
            for code, sentences in prompts.items():
                tokens = self._tokenizer(sentences)
                features = self._model.encode_text(tokens)
                features = features / features.norm(dim=-1, keepdim=True)
                mean = features.mean(dim=0)
                mean = mean / mean.norm()
                codes.append(code)
                vectors.append(mean.cpu().numpy())
        return codes, np.stack(vectors)

    def analyze(self, image: Image.Image) -> ImageFeatures:
        self._load()
        with self._torch.no_grad():
            pixels = self._preprocess(image.convert("RGB")).unsqueeze(0)
            features = self._model.encode_image(pixels)
            features = features / features.norm(dim=-1, keepdim=True)
            embedding = features[0].cpu().numpy()

        def scores(codes: list[str], matrix: np.ndarray) -> dict[str, float]:
            probabilities = softmax(LOGIT_SCALE * (matrix @ embedding))
            return {code: float(p) for code, p in zip(codes, probabilities)}

        presence = scores(self._presence_codes, self._presence_matrix)
        return ImageFeatures(
            embedding=embedding,
            category_scores=scores(self._category_codes, self._category_matrix),
            situation_scores=scores(self._situation_codes, self._situation_matrix),
            waste_score=presence["LITTERED"],
        )
