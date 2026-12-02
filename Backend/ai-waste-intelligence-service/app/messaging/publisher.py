"""
Publication ASYNCHRONE d'événements dans RabbitMQ (exchange topic "smartwaste.events").
MS6 annonce un fait ("analyse terminée") ; MS5 l'utilise pour notifier le citoyen et remplir l'historique.
Règle du cours : le producteur possède l'exchange, chaque consommateur possède sa propre file.
Si RabbitMQ est indisponible, l'analyse n'échoue pas : l'événement est simplement journalisé.
"""
import json
import logging
import uuid
from datetime import datetime, timezone
from typing import Any

from app.config import get_settings

log = logging.getLogger(__name__)

ANALYSIS_COMPLETED_KEY = "ai.analysis.completed"


def publish_event(routing_key: str, event_type: str, payload: dict[str, Any]) -> bool:
    settings = get_settings()
    event = {
        "eventId": str(uuid.uuid4()),   # identifiant unique : permet au consommateur d'ignorer les doublons
        "eventType": event_type,
        "occurredAt": datetime.now(timezone.utc).isoformat(),
        "source": settings.app_name,
        **payload,
    }
    if not settings.rabbitmq_enabled:
        log.info("RabbitMQ désactivé, événement non publié : %s", event)
        return False
    try:
        import pika
        params = pika.URLParameters(settings.rabbitmq_url)
        params.socket_timeout = 2
        params.connection_attempts = 1
        connection = pika.BlockingConnection(params)
        try:
            channel = connection.channel()
            channel.exchange_declare(exchange=settings.events_exchange, exchange_type="topic", durable=True)
            channel.basic_publish(
                exchange=settings.events_exchange,
                routing_key=routing_key,
                body=json.dumps(event, ensure_ascii=False).encode("utf-8"),
                properties=pika.BasicProperties(content_type="application/json", delivery_mode=2),
            )
        finally:
            connection.close()
        log.info("Événement %s publié (%s)", event_type, event["eventId"])
        return True
    except Exception as error:
        log.warning("RabbitMQ indisponible, événement %s non publié : %s", event_type, error)
        return False
