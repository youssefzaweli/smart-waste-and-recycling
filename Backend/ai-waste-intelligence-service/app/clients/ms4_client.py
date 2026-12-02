"""
Appel SYNCHRONE à MS4 (Waste Management) pour les conseils de tri d'une catégorie.
L'adresse de MS4 est trouvée par son nom dans Eureka (jamais d'URL en dur).
Si MS4 est éteint ou lent, on renvoie None : l'analyse reste valable, sans conseils.
"""
import logging
from typing import Any

import httpx

from app.config import get_settings

log = logging.getLogger(__name__)


def fetch_guidance(category_code: str) -> dict[str, Any] | None:
    settings = get_settings()
    path = f"/api/waste-categories/{category_code}/guidance"
    try:
        if settings.eureka_enabled:
            import py_eureka_client.eureka_client as eureka_client
            return eureka_client.do_service(
                settings.ms4_service_name, path,
                return_type="json", timeout=settings.ms4_timeout_seconds)
        # Sans Eureka (tests, développement) : appel direct sur le port de MS4
        response = httpx.get(f"http://localhost:8084{path}", timeout=settings.ms4_timeout_seconds)
        response.raise_for_status()
        return response.json()
    except Exception as error:  # MS4 éteint, lent, ou catégorie inconnue : on continue sans conseils
        log.warning("Conseils de tri indisponibles pour %s (MS4) : %s", category_code, error)
        return None
