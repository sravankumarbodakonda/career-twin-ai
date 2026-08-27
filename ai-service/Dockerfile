FROM python:3.12-slim

WORKDIR /app

RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

COPY requirements.txt .
# Plain `pip install torch` pulls the full CUDA/NVIDIA toolkit (multiple GB) even though
# this service only ever runs CPU inference (local dev, and typical CPU-only deployment
# targets like AWS Fargate). Installing the CPU-only wheel first keeps the image lean;
# the later install of the rest of requirements.txt sees torch already satisfied.
RUN pip install --no-cache-dir --index-url https://download.pytorch.org/whl/cpu torch
RUN pip install --no-cache-dir -r requirements.txt

COPY app ./app

EXPOSE 8000

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8000/health || exit 1

CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
