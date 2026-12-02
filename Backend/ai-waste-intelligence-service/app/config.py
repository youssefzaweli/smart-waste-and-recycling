"""Configuration du service, lue dans les variables d'environnement (ou un fichier .env)."""
from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    app_name: str = "ai-waste-intelligence-service"
    port: int = 8086

    # Base PostgreSQL dédiée à MS6 (créée par Backend/docker/postgres/init-databases.sql)
    database_url: str = "postgresql+psycopg://postgres:postgres@localhost:5432/ai_intelligence_db"

    # Eureka : le service s'enregistre sous AI-WASTE-INTELLIGENCE-SERVICE
    eureka_enabled: bool = True
    eureka_server: str = "http://localhost:8761/eureka/"
    instance_host: str = "localhost"

    # RabbitMQ : événement "ai.analysis.completed" pour MS5 (notifications / historique)
    rabbitmq_enabled: bool = True
    rabbitmq_url: str = "amqp://smartwaste:smartwaste@localhost:5672/"
    events_exchange: str = "smartwaste.events"

    # MS4 : conseils de tri d'une catégorie (appel direct via Eureka)
    ms4_service_name: str = "WASTE-MANAGEMENT-SERVICE"
    ms4_timeout_seconds: float = 2.0

    # Modèle : "clip" (OpenCLIP) ou "mock" (réponses simulées, sans modèle)
    model_backend: str = "clip"
    clip_model: str = "ViT-B-32"
    clip_pretrained: str = "laion2b_s34b_b79k"
    # Sous ce score, l'analyse est marquée "revue humaine recommandée"
    review_threshold: float = 0.6
    top_k: int = 3

    # Images reçues
    upload_dir: str = "uploads"
    max_image_mb: float = 8.0


@lru_cache
def get_settings() -> Settings:
    return Settings()
