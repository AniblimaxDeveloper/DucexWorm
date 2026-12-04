from fastapi import FastAPI
from fastapi.responses import StreamingResponse
from pydantic import BaseModel
from dotenv import load_dotenv
from app.orchestrator import orchestrator

load_dotenv() # Load API Key dari .env

app = FastAPI(title="DucexWorm Real API")

class ChatRequest(BaseModel):
    prompt: str
    model: str = "gpt-4o-mini"

@app.get("/v1/health")
async def health_check():
    return {"status": "healthy", "engine": "Dexcloud 6.5"}

@app.post("/v1/chat")
async def chat_endpoint(req: ChatRequest):
    return StreamingResponse(
        orchestrator.stream_chat(req.prompt, req.model),
        media_type="text/event-stream"
    )
