FROM python:3.12-slim

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY dota_tracker ./dota_tracker

VOLUME ["/app/data"]
ENV STATE_FILE=/app/data/state.json

CMD ["python", "-m", "dota_tracker.main"]
