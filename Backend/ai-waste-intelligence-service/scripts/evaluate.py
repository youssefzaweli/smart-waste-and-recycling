"""
Évalue le modèle sur un petit jeu d'images de test.

Organisation attendue (une sous-dossier par code de catégorie MS4) :
    dataset/
      PLASTIC/          bouteille1.jpg, sac.png ...
      PAPER_CARDBOARD/  carton.jpg ...
      GLASS/ ...

Lancement (depuis le dossier ai-waste-intelligence-service, venv activé) :
    python -m scripts.evaluate                 # dossier dataset/ par défaut
    python -m scripts.evaluate chemin/vers/images

Résultat : précision globale, précision par catégorie, part des images "à revoir par un humain",
matrice de confusion, et un fichier evaluation_results.csv avec le détail image par image.
"""
import csv
import sys
from collections import Counter, defaultdict
from pathlib import Path

from PIL import Image

from app.classifier import get_classifier
from app.classifier.prompts import CATEGORY_PROMPTS
from app.config import get_settings

IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".webp"}


def main(folder: str = "dataset") -> None:
    root = Path(folder)
    classifier = get_classifier()
    threshold = get_settings().review_threshold
    rows, confusion = [], defaultdict(Counter)

    for category_dir in sorted(p for p in root.iterdir() if p.is_dir()):
        expected = category_dir.name.upper()
        if expected not in CATEGORY_PROMPTS:
            print(f"Dossier ignoré (code inconnu de MS4) : {category_dir.name}")
            continue
        for image_path in sorted(category_dir.iterdir()):
            if image_path.suffix.lower() not in IMAGE_EXTENSIONS:
                continue
            features = classifier.analyze(Image.open(image_path).convert("RGB"))
            predicted, score = max(features.category_scores.items(), key=lambda item: item[1])
            confusion[expected][predicted] += 1
            rows.append({"image": str(image_path), "expected": expected, "predicted": predicted,
                         "score": round(score, 4), "correct": predicted == expected,
                         "needs_review": score < threshold})

    if not rows:
        print(f"Aucune image trouvée dans {root.resolve()} (voir dataset/README.md)")
        return

    correct = sum(r["correct"] for r in rows)
    review = sum(r["needs_review"] for r in rows)
    print(f"\nModèle : {classifier.model_name}")
    print(f"Images : {len(rows)} | précision globale : {correct / len(rows):.0%} "
          f"| à revoir par un humain (score < {threshold}) : {review / len(rows):.0%}\n")

    print(f"{'Catégorie':<18}{'Images':>8}{'Correctes':>11}{'Précision':>11}")
    for expected in sorted(confusion):
        total = sum(confusion[expected].values())
        ok = confusion[expected][expected]
        print(f"{expected:<18}{total:>8}{ok:>11}{ok / total:>11.0%}")

    print("\nConfusions (attendu -> prédit) :")
    for expected in sorted(confusion):
        mistakes = {p: n for p, n in confusion[expected].items() if p != expected}
        if mistakes:
            print(f"  {expected} -> " + ", ".join(f"{p} ({n})" for p, n in sorted(mistakes.items())))

    with open("evaluation_results.csv", "w", newline="", encoding="utf-8") as file:
        writer = csv.DictWriter(file, fieldnames=list(rows[0]))
        writer.writeheader()
        writer.writerows(rows)
    print("\nDétail image par image : evaluation_results.csv")


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "dataset")
