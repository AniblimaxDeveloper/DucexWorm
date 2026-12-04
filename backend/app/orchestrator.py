import os
import httpx
import json
from fastapi.responses import StreamingResponse

class DexcloudOrchestrator:
    def __init__(self):
        self.api_key = os.getenv("OPENAI_API_KEY")
        self.base_url = os.getenv("OPENAI_BASE_URL", "https://api.openai.com/v1")

    async def stream_chat(self, prompt: str, model: str = "gpt-4o-mini"):
        if not self.api_key:
            yield f"data: {json.dumps({'error': 'API Key belum diset di backend .env'})}\n\n"
            return

        headers = {
            "Authorization": f"Bearer {self.api_key}",
            "Content-Type": "application/json"
        }
        payload = {
            "model": model,
            "messages": [{"role": "user", "content": prompt}],
            "stream": True
        }

        async with httpx.AsyncClient() as client:
            async with client.stream("POST", f"{self.base_url}/chat/completions", headers=headers, json=payload, timeout=30.0) as response:
                if response.status_code != 200:
                    error_body = await response.aread()
                    yield f"data: {json.dumps({'error': f'Provider Error: {response.status_code}', 'detail': error_body.decode()})}\n\n"
                    return

                async for line in response.aiter_lines():
                    if line.startswith("data: "):
                        data = line[6:]
                        if data != "[DONE]":
                            try:
                                parsed = json.loads(data)
                                delta = parsed["choices"][0]["delta"].get("content", "")
                                if delta:
                                    yield f"data: {json.dumps({'event': 'delta', 'text': delta})}\n\n"
                            except json.JSONDecodeError:
                                pass
                yield f"data: {json.dumps({'event': 'complete'})}\n\n"

orchestrator = DexcloudOrchestrator()
