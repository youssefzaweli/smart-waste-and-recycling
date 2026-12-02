"""
MS6 - AI Waste Intelligence Service (Python / FastAPI).

Démarrage : uvicorn app.main:app --port 8086
Swagger   : http://localhost:8086/docs
"""
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.responses import JSONResponse
from sqlalchemy import text

from app.config import get_settings
from app.db import Base, engine
from app.routers import analysis

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s [ms6] %(name)s : %(message)s")
log = logging.getLogger("ms6")


@asynccontextmanager
async def lifespan(_: FastAPI):
    settings = get_settings()
    Base.metadata.create_all(bind=engine)   # crée les tables si elles n'existent pas
    if settings.eureka_enabled:
        try:
            import py_eureka_client.eureka_client as eureka_client
            await eureka_client.init_async(
                eureka_server=settings.eureka_server,
                app_name=settings.app_name,
                instance_host=settings.instance_host,
                instance_port=settings.port,
                health_check_url=f"http://{settings.instance_host}:{settings.port}/health",
                status_page_url=f"http://{settings.instance_host}:{settings.port}/info",
            )
            log.info("Enregistré dans Eureka sous %s", settings.app_name.upper())
        except Exception as error:
            log.warning("Eureka injoignable, le service démarre quand même : %s", error)
    yield
    if settings.eureka_enabled:
        try:
            import py_eureka_client.eureka_client as eureka_client
            await eureka_client.stop_async()
        except Exception:
            pass


app = FastAPI(
    title="MS6 - AI Waste Intelligence Service",
    version="0.1.0",
    description="Analyse des photos de déchets par vision par ordinateur (OpenCLIP, exécuté localement). "
                "Les résultats sont des suggestions à valider par un humain.",
    lifespan=lifespan,
)
app.include_router(analysis.router)


@app.get("/health", tags=["Observabilité"], summary="État du service et de sa base (utilisé par Eureka)")
def health():
    try:
        with engine.connect() as connection:
            connection.execute(text("SELECT 1"))
        database = "UP"
    except Exception:
        database = "DOWN"
    status = "UP" if database == "UP" else "DOWN"
    # 503 quand la base est tombée : Eureka marque alors l'instance DOWN
    return JSONResponse(status_code=200 if status == "UP" else 503,
                        content={"status": status, "components": {"db": database}})


@app.get("/info", tags=["Observabilité"], summary="Informations sur le service")
def info():
    settings = get_settings()
    return {"app": {"name": "AI Waste Intelligence Service (MS6)", "version": "0.1.0",
                    "modelBackend": settings.model_backend}}
