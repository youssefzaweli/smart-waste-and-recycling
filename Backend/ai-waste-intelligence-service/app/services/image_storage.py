"""Vérifie et enregistre les images reçues (format, taille, image lisible)."""
import io
import uuid
from pathlib import Path

from fastapi import HTTPException, UploadFile
from PIL import Image, UnidentifiedImageError

from app.config import get_settings

ALLOWED_TYPES = {"image/jpeg": ".jpg", "image/png": ".png", "image/webp": ".webp"}


def read_image(upload: UploadFile) -> tuple[Image.Image, bytes, str]:
    settings = get_settings()
    if upload.content_type not in ALLOWED_TYPES:
        raise HTTPException(status_code=415, detail="Format accepté : JPEG, PNG ou WEBP")
    data = upload.file.read()
    if not data:
        raise HTTPException(status_code=400, detail="Le fichier image est vide")
    if len(data) > settings.max_image_mb * 1024 * 1024:
        raise HTTPException(status_code=413, detail=f"Image trop lourde (maximum {settings.max_image_mb:g} Mo)")
    try:
        image = Image.open(io.BytesIO(data))
        image.load()
    except (UnidentifiedImageError, OSError):
        raise HTTPException(status_code=400, detail="Le fichier n'est pas une image lisible")
    return image.convert("RGB"), data, ALLOWED_TYPES[upload.content_type]


def save_image(data: bytes, extension: str) -> str:
    """Enregistre l'image sous un nom unique et renvoie ce nom (imageReference)."""
    folder = Path(get_settings().upload_dir)
    folder.mkdir(parents=True, exist_ok=True)
    name = f"{uuid.uuid4().hex}{extension}"
    (folder / name).write_bytes(data)
    return name
