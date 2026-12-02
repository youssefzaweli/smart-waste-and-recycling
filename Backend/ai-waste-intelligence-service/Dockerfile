# Image Python avec PyTorch en version CPU (pas de carte graphique nécessaire)
FROM python:3.12-slim
WORKDIR /app
ENV PYTHONDONTWRITEBYTECODE=1 PYTHONUNBUFFERED=1 HF_HOME=/models
COPY requirements.txt requirements-ml.txt ./
RUN pip install --no-cache-dir -r requirements.txt \
 && pip install --no-cache-dir torch --index-url https://download.pytorch.org/whl/cpu \
 && pip install --no-cache-dir open_clip_torch>=2.29
COPY app ./app
COPY scripts ./scripts
EXPOSE 8086
# --host 0.0.0.0 : accessible depuis les autres conteneurs
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8086"]
