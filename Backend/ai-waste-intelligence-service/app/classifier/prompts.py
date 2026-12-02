"""
Prompts de classification "zero-shot" pour CLIP.

Principe : CLIP compare l'image à des phrases. La phrase la plus proche de l'image l'emporte.
On décrit donc chaque catégorie par plusieurs phrases (en anglais : CLIP a été entraîné en anglais),
et on fait la moyenne de leurs vecteurs. Ajouter une phrase bien choisie améliore souvent le résultat :
c'est ici qu'on ajuste le modèle, sans réentraînement.

Les codes de catégorie sont EXACTEMENT ceux de MS4 (Waste Management Service).
"""

CATEGORY_PROMPTS: dict[str, list[str]] = {
    "PLASTIC": [
       "a photo of a plastic bottle",
        "a photo of a transparent plastic water bottle",
        "a photo of a crushed plastic bottle",
        "a photo of plastic packaging",
        "a photo of a plastic bag",
        "a photo of a plastic yogurt pot",
    ],
    "PAPER_CARDBOARD": [
        "a photo of a cardboard box",
        "a photo of a pizza box",
        "a photo of newspapers",
        "a photo of paper waste",
    ],
    "GLASS": [
        "a photo of a glass wine bottle",
        "a photo of a brown glass beer bottle",
        "a photo of a glass jar with a metal lid",
    ],
    "METAL": [
        "a photo of an aluminium drink can",
        "a photo of a tin can",
        "a photo of scrap metal",
    ],
    "TEXTILE": [
        "a photo of old clothes",
        "a photo of a pile of used textiles",
        "a photo of old shoes",
    ],
    "ELECTRONIC": [
        "a photo of a mobile phone",
        "a photo of electronic waste",
        "a photo of a broken laptop",
        "a photo of cables and chargers",
    ],
    "HAZARDOUS": [
        "a photo of used batteries",
        "a photo of a light bulb",
        "a photo of paint cans",
        "a photo of chemical product containers",
    ],
    "BULKY": [
        "a photo of an old mattress",
        "a photo of abandoned furniture",
        "a photo of a broken appliance left on the street",
    ],
    "GENERAL": [
        "a photo of food waste",
        "a photo of a used tissue",
        "a photo of mixed household garbage",
    ],
}

# Situations repérées sur les photos de signalements (MS1)
SITUATION_PROMPTS: dict[str, list[str]] = {
    "OVERFLOWING_BIN": [
        "a photo of an overflowing trash bin",
        "a full garbage container with rubbish piled around it",
    ],
    "ILLEGAL_DUMP": [
        "a photo of illegal dumping of waste on the street",
        "a pile of garbage dumped on a vacant lot",
        "trash scattered on the ground in nature",
    ],
    "NONE": [
        "a close-up photo of a single household object",
        "a photo of a clean street",
        "a photo of an object on a table",
    ],
}

# Présence de déchets dans un lieu (comparaison avant / après d'une collecte volontaire)
WASTE_PRESENCE_PROMPTS: dict[str, list[str]] = {
    "LITTERED": [
        "a photo of a place littered with trash",
        "garbage lying on the ground",
        "a dirty beach covered with plastic waste",
    ],
    "CLEAN": [
        "a photo of a clean place without any trash",
        "a clean beach",
        "a clean park with no litter",
    ],
}

# Repli local si MS4 ne répond pas (MS4 reste la référence via son champ "recyclable")
RECYCLABLE_CATEGORIES: set[str] = {"PLASTIC", "PAPER_CARDBOARD", "GLASS", "METAL", "TEXTILE", "ELECTRONIC"}
