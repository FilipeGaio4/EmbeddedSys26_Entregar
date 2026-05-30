from fastapi import FastAPI, HTTPException
from fastapi.responses import HTMLResponse
from pydantic import BaseModel
from typing import List, Optional
import time

app = FastAPI()

class RFSignal(BaseModel):
    name: str
    timings: List[int]
    count: int
    timestamp: Optional[float] = None

class Command(BaseModel):
    action: str
    params: Optional[dict] = None

signal_history: List[RFSignal] = []
command_queue: List[Command] = []

@app.get("/", response_class=HTMLResponse)
def dashboard():
    signals_html = ""
    for idx, s in enumerate(signal_history):
        signals_html += f"""
        <li style='margin-bottom: 10px; border-bottom: 1px solid #333; padding-bottom: 5px;'>
            <strong>{s.name}</strong> ({s.count} pulses) <br/>
            <small style='color: #888;'>Captured: {time.ctime(s.timestamp)}</small><br/>
            <button onclick="replay({idx})" style='margin-top:5px; padding:5px; background:#2196F3; border:none; color:white; cursor:pointer;'>RETRANSMIT SIGNAL</button>
        </li>
        """

    return f"""
    <html>
        <head>
            <title>RF433 Control Center</title>
            <style>
                button:hover {{ opacity: 0.8; }}
                button:active {{ transform: translateY(2px); }}
            </style>
        </head>
        <body style='font-family: sans-serif; background: #121212; color: #e0e0e0; padding: 20px;'>
            <h1 style='color: #4CAF50;'>RF433 Analysis Tool Dashboard</h1>
            <hr style='border: 0.5px solid #333;'/>

            <div style='display: flex; gap: 20px;'>
                <div style='flex: 1; background: #1e1e1e; padding: 20px; border-radius: 8px;'>
                    <h2>System Control</h2>
                    <button onclick="issue('SNIFF_AUTO')" style='width: 100%; margin-bottom: 10px; padding:15px; background:#4CAF50; border:none; color:white; cursor:pointer; font-weight:bold;'>AUTOMATIC ACQUISITION</button>

                    <div style='display: flex; gap: 5px; margin-bottom: 10px;'>
                        <input type="number" id="raw_duration" value="5" style="width: 60px; padding: 10px; background: #333; color: white; border: 1px solid #555;">
                        <button onclick="issue('SNIFF_RAW', {{duration: document.getElementById('raw_duration').value}})" style='flex-grow: 1; padding:15px; background:#9C27B0; border:none; color:white; cursor:pointer; font-weight:bold;'>MANUAL RAW CAPTURE</button>
                    </div>

                    <button onclick="issue('JAM')" style='width: 100%; margin-bottom: 10px; padding:15px; background:#f44336; border:none; color:white; cursor:pointer; font-weight:bold;'>TRANSMIT INTERFERENCE</button>
                    <button onclick="issue('STOP')" style='width: 100%; padding:15px; background:#ff9800; border:none; color:white; cursor:pointer; font-weight:bold;'>TERMINATE ALL</button>
                </div>

                <div style='flex: 2; background: #1e1e1e; padding: 20px; border-radius: 8px;'>
                    <h2>Signal Repository</h2>
                    <ul style='list-style: none; padding: 0;'>{signals_html or "<li>No signals captured yet.</li>"}</ul>
                </div>
                </div>

                <script>
                function issue(action, params = null) {{
                    fetch('/issue_command', {{
                        method: 'POST',
                        headers: {{'Content-Type': 'application/json'}},
                        body: JSON.stringify({{action: action, params: params}})
                    }}).then(r => console.log('Command Queued: ' + action));
                }}
                function replay(index) {{
                    fetch('/issue_command', {{
                        method: 'POST',
                        headers: {{'Content-Type': 'application/json'}},
                        body: JSON.stringify({{
                            action: 'REPLAY', 
                            params: {{signal_index: index}}
                        }})
                    }}).then(r => alert('Replay command queued for signal index ' + index));
                }}
            </script>
        </body>
    </html>
    """

@app.post("/upload_signal")
async def upload_signal(signal: RFSignal):
    signal.timestamp = signal.timestamp or time.time()
    signal_history.append(signal)
    return {"status": "success", "index": len(signal_history) - 1}

@app.get("/poll_command")
def poll_command():
    if not command_queue:
        return {"action": "IDLE"}
    cmd = command_queue.pop(0)

    if cmd.action == "REPLAY":
        idx = cmd.params.get("signal_index")
        if idx is not None and idx < len(signal_history):
            cmd.params["timings"] = signal_history[idx].timings
            cmd.params["count"] = signal_history[idx].count
    return cmd

@app.get("/signals")
def get_signals():
    return signal_history

@app.post("/issue_command")
def issue_command(cmd: Command):
    command_queue.append(cmd)
    return {"status": "command_queued", "queue_size": len(command_queue)}

@app.get("/clear_commands")
def clear_commands():
    command_queue.clear()
    return {"status": "cleared"}

@app.get("/ping")
def ping():
    return {"status": "online", "timestamp": time.time()}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
