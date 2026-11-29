#!/usr/bin/env python3
"""Process pending app messages with the same short reply engine as the bot.

    python3 bridge/process.py

This is a local FAQ/chat engine, not a full cloud LLM. A real agent backend can
replace smart_reply without changing the Android app.
"""
import json, sys, time
from pathlib import Path

ROOT = Path(__file__).resolve().parent
DATA = Path(__import__("os").environ.get("BOTTALK_BRIDGE_DATA", str(ROOT / "data.json")))
AGENT = Path("/data/user/0/ai.antigem/files/home/projects/hvnixo-marketing-agent")
sys.path.insert(0, str(AGENT))
from hvnixo_agent.telegram_manager import smart_reply  # noqa: E402

d = json.loads(DATA.read_text(encoding="utf-8")) if DATA.exists() else {"messages": []}
n = 0
for m in d.get("messages", []):
    if m.get("from_bot") or m.get("status") == "done":
        continue
    d["messages"].append({"id": int(time.time() * 1000) + n, "text": smart_reply(m.get("text", "")),
                          "from_bot": True, "ts": int(time.time()), "status": "done"})
    m["status"] = "done"
    n += 1
DATA.write_text(json.dumps(d, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
print(f"processed {n} message(s)")
