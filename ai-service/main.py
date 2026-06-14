"""
AI Microservice for Xeno CRM
Provides Nemotron-powered segment suggestions, message drafting, and product recommendations via OpenRouter.
"""

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import os
import logging
import requests

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(title="Xeno CRM AI Service", version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)



OPENROUTER_API_KEY = os.getenv("OPENROUTER_API_KEY")
if not OPENROUTER_API_KEY:
    logger.warning("OPENROUTER_API_KEY not set! AI features will not work.")


class SegmentRequest(BaseModel):
    customerDataSummary: str


class MessageRequest(BaseModel):
    segmentDescription: str
    productContext: str


class RecommendRequest(BaseModel):
    segmentDescription: str
    productCatalog: str


class ContentSafetyRequest(BaseModel):
    content: str


def evaluate_content_safety(content: str) -> bool:
    """Evaluate content safety using Nemotron via OpenRouter. Returns True if safe, False if unsafe."""
    try:
        response = requests.post(
            url="https://openrouter.ai/api/v1/chat/completions",
            headers={
                "Authorization": f"Bearer {OPENROUTER_API_KEY}",
                "Content-Type": "application/json"
            },
            json={
                "model": "nvidia/nemotron-3.5-content-safety:free",
                "messages": [{"role": "user", "content": content}]
            }
        )
        data = response.json()
        if "choices" in data and len(data["choices"]) > 0:
            safety_content = data["choices"][0]["message"]["content"].lower()
            if "unsafe" in safety_content:
                return False
        return True
    except Exception as e:
        logger.error(f"Content safety check failed: {e}")
        return True


def call_openrouter_llm(prompt: str) -> str:
    """Call OpenRouter API with a free generative LLM."""
    try:
        response = requests.post(
            url="https://openrouter.ai/api/v1/chat/completions",
            headers={
                "Authorization": f"Bearer {OPENROUTER_API_KEY}",
                "Content-Type": "application/json"
            },
            json={
                "model": "nvidia/nemotron-3-super-120b-a12b:free",
                "messages": [{"role": "user", "content": prompt}]
            }
        )
        data = response.json()
        if "choices" in data and len(data["choices"]) > 0:
            result = data["choices"][0]["message"]["content"]
            result = result.replace('*', '')
            if not evaluate_content_safety(result):
                return "[Blocked by Content Safety Filter] The generated content did not pass safety guidelines."
            return result
        return "Failed to generate content."
    except Exception as e:
        logger.error(f"OpenRouter API error: {e}")
        return f"AI service encountered an error: {str(e)}"


@app.get("/health")
def health():
    return {"status": "healthy", "service": "ai-service"}


@app.post("/ai/suggest-segments")
def suggest_segments(req: SegmentRequest):
    prompt = f"""You are an AI assistant for a fashion CRM platform. Based on the following customer data summary, 
suggest 4-5 meaningful customer segments that a fashion marketer could target with campaigns.

For each segment, provide:
1. A clear segment name
2. A brief description
3. The filter criteria (using fields: gender, stylePreference, colorPreference, recommendedSize, activityLevel, minAge, maxAge)
4. Estimated audience size hint

Customer Data Summary:
{req.customerDataSummary}

Format your response as clear, actionable segment suggestions that a marketer can directly use.
Keep it concise and practical."""

    result = call_openrouter_llm(prompt)
    return {"result": result}


@app.post("/ai/draft-message")
def draft_message(req: MessageRequest):
    prompt = f"""You are a fashion marketing copywriter for a CRM platform. Draft a personalized campaign message 
for the following customer segment. The message should:

1. Be warm, engaging, and personalized (use [Customer Name] as placeholder)
2. Reference relevant products from the catalog
3. Include a call-to-action
4. Be concise (2-3 sentences max)
5. Feel premium and on-brand for fashion

Target Segment:
{req.segmentDescription}

Available Products:
{req.productContext}

Write exactly ONE message template. Use [Customer Name] as the name placeholder.
Do not include subject lines or metadata, just the message body."""

    result = call_openrouter_llm(prompt)
    return {"result": result}


@app.post("/ai/recommend-products")
def recommend_products(req: RecommendRequest):
    prompt = f"""You are a fashion product recommendation engine for a CRM platform. 
Based on the customer segment below, recommend the TOP 5 most relevant products from the catalog.

For each recommended product, explain briefly why it's a good match for this segment.

Customer Segment:
{req.segmentDescription}

Product Catalog:
{req.productCatalog}

Format your response as a numbered list with product name and reason for recommendation.
Be specific and reference actual products from the catalog."""

    result = call_openrouter_llm(prompt)
    return {"result": result}


@app.post("/ai/check-content-safety")
def check_content_safety(req: ContentSafetyRequest):
    try:
        is_safe = evaluate_content_safety(req.content)
        return {"is_safe": is_safe, "message": "Content is safe." if is_safe else "Content is unsafe."}
    except Exception as e:
        logger.error(f"OpenRouter API error: {e}")
        return {"error": f"Content safety check failed: {str(e)}"}


if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("PORT", 8081))
    uvicorn.run(app, host="0.0.0.0", port=port)
