#!/usr/bin/env python3
"""Local secure bridge between BotTalk Android app and the existing Nixo agent.

    python3 bridge/server.py

Never put the Telegram token in the APK. This bridge stays on the phone.
"""
from __future__ import annotations
import json, os, time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlparse, parse_qs

DATA = Path(os.environ.get("BOTTALK_BRIDGE_DATA", str(Path(__file__).resolve().parent / "data.json")))

def load():
    if DATA.exists():
        return json.loads(DATA.read_text(encoding="utf-8"))
    return {"messages": []}

def save(d):
    DATA.write_text(json.dumps(d, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    os.chmod(DATA, 0o600)

class H(BaseHTTPRequestHandler):
    def _json(self, obj, code=200):
        body = json.dumps(obj).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        u = urlparse(self.path)
        if u.path == "/health":
            return self._json({"ok": True, "service": "bottalk-bridge"})
        if u.path == "/status":
            agent = Path("/data/user/0/ai.antigem/files/home/projects/hvnixo-marketing-agent")
            agent_connected, channel_ready = False, False
            try:
                import sys
                sys.path.insert(0, str(agent))
                from hvnixo_agent.telegram_manager import credentials
                token, channel = credentials()
                agent_connected, channel_ready = bool(token), bool(channel)
            except Exception:
                pass
            return self._json({"ok": True, "service": "bottalk-bridge",
                               "agent_connected": agent_connected, "channel_ready": channel_ready})
        if u.path == "/poll":
            since = int(parse_qs(u.query).get("since", ["0"])[0])
            d = load()
            items = [m for m in d["messages"] if m["id"] > since]
            return self._json({"messages": items})
        self._json({"ok": False, "error": "not found"}, 404)

    def do_POST(self):
        if urlparse(self.path).path != "/send":
            return self._json({"ok": False, "error": "not found"}, 404)
        try:
            n = int(self.headers.get("Content-Length", 0))
            payload = json.loads(self.rfile.read(n).decode("utf-8"))
            text = str(payload.get("text", "")).strip()
        except Exception:
            return self._json({"ok": False, "error": "bad json"}, 400)
        if not text:
            return self._json({"ok": False, "error": "empty text"}, 400)
        d = load()
        mid = int(time.time() * 1000)
        d["messages"].append({"id": mid, "text": text[:4000], "from_bot": False,
                              "ts": int(time.time()), "status": "pending"})
        save(d)
        self._json({"ok": True, "id": mid})

    def log_message(self, *_a):
        pass

if __name__ == "__main__":
    print("BotTalk bridge on http://127.0.0.1:8765")
    ThreadingHTTPServer(("127.0.0.1", 8765), H).serve_forever()
