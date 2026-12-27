"""A local stand-in for the Claude API, so the Python labs run free and offline.

It doesn't think. It plays back replies we wrote in advance, one list per agent, and it
keeps every request, so you can look at what each agent was really sent.
"""
import json
import os
import tempfile
import threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer


def say(text):
    return [{"type": "text", "text": text}]


def call(*tools):
    """call(("tool_name", {input}), ...): several calls in one reply run side by side."""
    return [{"type": "tool_use", "name": name, "input": given} for name, given in tools]


class StandIn:
    def __init__(self, scripts):
        """scripts: {"main": [...], "words from an agent's system prompt": [...]}"""
        self.scripts, self.turn, self.requests = scripts, {}, []
        self.lock = threading.Lock()
        outer = self

        class Handler(BaseHTTPRequestHandler):
            def log_message(self, *args):
                pass

            def do_GET(self):
                self.reply(b'{"data":[]}', "application/json")

            def do_POST(self):
                body = json.loads(self.rfile.read(int(self.headers.get("content-length", 0))) or b"{}")
                if "count_tokens" in self.path:
                    return self.reply(b'{"input_tokens":10}', "application/json")
                message = outer.next_message(body)
                if body.get("stream"):
                    self.reply(outer.as_stream(message), "text/event-stream")
                else:
                    self.reply(json.dumps(message).encode(), "application/json")

            def reply(self, data, kind):
                self.send_response(200)
                self.send_header("content-type", kind)
                self.send_header("content-length", str(len(data)))
                self.end_headers()
                self.wfile.write(data)

        self.server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        threading.Thread(target=self.server.serve_forever, daemon=True).start()

    def env(self):
        """Settings that send the SDK here, with a dummy key and an empty home folder."""
        return {"ANTHROPIC_BASE_URL": f"http://127.0.0.1:{self.server.server_port}",
                "ANTHROPIC_API_KEY": "offline", "CLAUDE_CONFIG_DIR": tempfile.mkdtemp(),
                "CLAUDE_CODE_DISABLE_NONESSENTIAL_TRAFFIC": "1", "PATH": os.environ["PATH"]}

    def next_message(self, body):
        system = json.dumps(body.get("system", ""))
        with self.lock:
            who = next((k for k in self.scripts if k != "main" and k in system), "main")
            if not body.get("tools"):
                content = say("ok")
            else:
                at = self.turn.get(who, 0)
                self.turn[who] = at + 1
                content = self.scripts[who][min(at, len(self.scripts[who]) - 1)]
                self.requests.append((who, body))
            number = len(self.requests)
        content = [dict(b, id=f"toolu_{number}_{i}") if b["type"] == "tool_use" else b
                   for i, b in enumerate(content)]
        uses_tools = any(b["type"] == "tool_use" for b in content)
        return {"id": f"msg_{number}", "type": "message", "role": "assistant", "model": body.get("model"),
                "content": content, "stop_reason": "tool_use" if uses_tools else "end_turn",
                "stop_sequence": None, "usage": {"input_tokens": 100, "output_tokens": 20}}

    @staticmethod
    def as_stream(message):
        out = []

        def event(kind, **data):
            out.append(f"event: {kind}\ndata: {json.dumps(dict(type=kind, **data))}\n\n")

        event("message_start", message=dict(message, content=[], stop_reason=None))
        for i, block in enumerate(message["content"]):
            if block["type"] == "text":
                event("content_block_start", index=i, content_block={"type": "text", "text": ""})
                event("content_block_delta", index=i, delta={"type": "text_delta", "text": block["text"]})
            else:
                event("content_block_start", index=i, content_block=dict(block, input={}))
                event("content_block_delta", index=i,
                      delta={"type": "input_json_delta", "partial_json": json.dumps(block["input"])})
            event("content_block_stop", index=i)
        event("message_delta", delta={"stop_reason": message["stop_reason"], "stop_sequence": None},
              usage=message["usage"])
        event("message_stop")
        return "".join(out).encode()

    def first_message_to(self, who):
        """The exact text an agent started with."""
        body = next(b for name, b in self.requests if name == who)
        content = body["messages"][0]["content"]
        return content if isinstance(content, str) else "\n".join(b.get("text", "") for b in content)

    def close(self):
        self.server.shutdown()
