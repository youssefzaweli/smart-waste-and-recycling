"""
Comparaison avant / après d'une collecte volontaire.

Deux mesures :
  1. same_place_similarity : les deux photos montrent-elles le même lieu ? (similarité des vecteurs d'image)
  2. waste_score avant et après : y a-t-il moins de déchets visibles ?
Le résultat est un INDICE pour l'agent qui valide, jamais une preuve.
"""
from app.classifier.base import ImageFeatures, cosine_similarity

SAME_PLACE_MIN_SIMILARITY = 0.5   # en dessous, les photos ne semblent pas montrer le même lieu
MIN_IMPROVEMENT = 0.2             # baisse minimale du score de déchets pour parler d'amélioration


def compare(before: ImageFeatures, after: ImageFeatures) -> tuple[str, float]:
    similarity = cosine_similarity(before.embedding, after.embedding)
    if similarity < SAME_PLACE_MIN_SIMILARITY:
        return "UNCERTAIN", similarity
    drop = before.waste_score - after.waste_score
    if drop >= MIN_IMPROVEMENT:
        return "IMPROVED", similarity
    if drop <= 0.05:
        return "NO_VISIBLE_IMPROVEMENT", similarity
    return "UNCERTAIN", similarity
