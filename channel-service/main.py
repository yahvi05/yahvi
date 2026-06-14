"""
Stubbed Channel Service for Xeno CRM
Simulates message delivery with realistic async callbacks.
Does NOT actually deliver messages — it simulates the full lifecycle:
SENT → DELIVERED → OPENED → READ → CLICKED (or FAILED)
"""

from fastapi import FastAPI, BackgroundTasks
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import httpx
import asyncio
import random
import logging
import os

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(title="Xeno CRM Channel Service", version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


class SendRequest(BaseModel):
    communicationId: int
    recipient: str
    recipientName: str
    message: str
    channel: str = "SMS"
    callbackUrl: str = os.getenv("BACKEND_URL", "http://localhost:8080") + "/api/communications/callback"


async def send_callback(callback_url: str, communication_id: int, status: str):
    """Send a status callback to the CRM backend."""
    try:
        async with httpx.AsyncClient(timeout=10.0) as client:
            response = await client.post(callback_url, json={
                "communicationId": communication_id,
                "status": status
            })
            logger.info(f"Callback sent: comm={communication_id} status={status} response={response.status_code}")
    except Exception as e:
        logger.error(f"Callback failed: comm={communication_id} status={status} error={e}")


async def simulate_delivery(req: SendRequest):
    """
    Simulate the full delivery lifecycle with realistic delays.
    
    Flow:
    - 90% chance: SENT → DELIVERED → possibly OPENED → READ → CLICKED
    - 10% chance: FAILED
    
    Each transition has a random delay (1-3 seconds) to simulate async behavior.
    """
    comm_id = req.communicationId
    callback_url = req.callbackUrl

    # Step 1: Simulate sending (small delay)
    await asyncio.sleep(random.uniform(0.5, 1.5))

    # 10% failure rate
    if random.random() < 0.10:
        await send_callback(callback_url, comm_id, "FAILED")
        logger.info(f"Communication {comm_id} FAILED (simulated)")
        return

    # Step 2: SENT
    await send_callback(callback_url, comm_id, "SENT")
    await asyncio.sleep(random.uniform(1.0, 3.0))

    # Step 3: DELIVERED (95% of sent messages get delivered)
    if random.random() < 0.95:
        await send_callback(callback_url, comm_id, "DELIVERED")
        await asyncio.sleep(random.uniform(1.0, 4.0))

        # Step 4: OPENED (70% of delivered messages are opened)
        if random.random() < 0.70:
            await send_callback(callback_url, comm_id, "OPENED")
            await asyncio.sleep(random.uniform(0.5, 2.0))

            # Step 5: READ (60% of opened messages are read)
            if random.random() < 0.60:
                await send_callback(callback_url, comm_id, "READ")
                await asyncio.sleep(random.uniform(0.5, 2.0))

                # Step 6: CLICKED (40% of read messages result in a click)
                if random.random() < 0.40:
                    await send_callback(callback_url, comm_id, "CLICKED")


@app.get("/health")
def health():
    return {"status": "healthy", "service": "channel-service"}


@app.post("/channel/send")
async def send_message(req: SendRequest, background_tasks: BackgroundTasks):
    """
    Receive a message to 'send'. Does not actually deliver anything.
    Instead, starts an async simulation that sends callbacks back to the CRM.
    """
    logger.info(f"Received send request: comm={req.communicationId} to={req.recipientName}")

    # Launch delivery simulation in background
    background_tasks.add_task(simulate_delivery, req)

    return {
        "status": "accepted",
        "communicationId": req.communicationId,
        "message": "Message queued for delivery simulation"
    }


if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("PORT", 8082))
    uvicorn.run(app, host="0.0.0.0", port=port)
