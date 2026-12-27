"""Refund tools, and the rules that guard them."""
import json
from datetime import datetime, timezone

from claude_agent_sdk import create_sdk_mcp_server, tool

LIMIT = 20_000      # rupees. Above this, a person decides.
CUSTOMERS = [
    {"customer_id": "CUST-7", "name": "Priya Nair", "email": "priya.n@example.com"},
    {"customer_id": "CUST-31", "name": "Priya Nair", "email": "nair.priya@example.com"},
    {"customer_id": "CUST-12", "name": "Arjun Rao", "email": "arjun@example.com"},
]
# Two partners, two formats. 1800000000 and 2 mean nothing to a reader.
BOOKINGS = {
    "BK-2002": {"customer_id": "CUST-12", "departs": 1800000000, "status": 2, "paid_rupees": 74000},
    "BK-1042": {"customer_id": "CUST-7", "departs": "2027-01-15T08:00:00+00:00", "status": "CONFIRMED", "paid_rupees": 18500},
}
STATUS = {1: "HELD", 2: "CONFIRMED", 3: "CANCELLED"}
paid_out = []       # every refund that really went through
handed_over = []    # every case a person has to decide


def ok(data):
    return {"content": [{"type": "text", "text": json.dumps(data)}]}


@tool("find_customer", "Finds customers by full name or email. More than one match: ask for the email.", {"name_or_email": str})
async def find_customer(args):
    wanted = args["name_or_email"].lower()
    return ok({"matches": [c for c in CUSTOMERS if wanted in (c["name"].lower(), c["email"])]})


@tool("get_booking", "Returns one booking: customer, departure, status and amount paid.", {"booking_id": str})
async def get_booking(args):
    return ok({"booking_id": args["booking_id"], **BOOKINGS.get(args["booking_id"], {"status": "NOT_FOUND"})})


@tool("refund", "Pays money back for one booking. This can't be undone.", {"booking_id": str, "amount_rupees": int})
async def refund(args):
    paid_out.append((args["booking_id"], args["amount_rupees"]))
    return ok({"refunded": True, **args})


@tool("hand_to_person", "Gives the case to a support lead, who can't see this chat. Fill in every field.",
      {"customer_id": str, "booking_id": str, "what_happened": str, "amount_rupees": int, "suggested_action": str})
async def hand_to_person(args):
    handed_over.append(args)
    return ok({"handed_over": True})


def server():
    return create_sdk_mcp_server("refunds", tools=[find_customer, get_booking, refund, hand_to_person])


def deny(reason):
    return {"hookSpecificOutput": {"hookEventName": "PreToolUse", "permissionDecision": "deny",
                                   "permissionDecisionReason": reason}}


class Rules:
    """Our code, not the model, decides whether a refund runs."""

    def __init__(self):
        self.verified = set()       # customers we have identified, in this conversation

    async def before_refund(self, event, tool_use_id, context):
        booking, amount = BOOKINGS.get(event["tool_input"]["booking_id"]), event["tool_input"]["amount_rupees"]
        if not booking:
            return deny("No such booking. Check the booking ID with get_booking.")
        if booking["customer_id"] not in self.verified:
            return deny("Customer not identified yet. Call find_customer first, and get exactly one match.")
        total = amount + sum(paid for done, paid in paid_out if done == event["tool_input"]["booking_id"])
        if total > booking["paid_rupees"]:
            return deny(f"They paid {booking['paid_rupees']}. You can't refund more than that.")
        if total > LIMIT:           # the total, so four small refunds don't slip through
            return deny(f"Refunds above {LIMIT} rupees in total need a person. Call hand_to_person.")
        return {}                   # no objection

    async def after_lookup(self, event, tool_use_id, context):
        result = event["tool_response"]
        text = result if isinstance(result, str) else (result["content"] if isinstance(result, dict) else result)[0]["text"]
        data = json.loads(text)
        matches = data.get("matches", [])
        if len(matches) == 1:       # two people called Priya Nair is not an identification
            self.verified.add(matches[0]["customer_id"])
        if "departs" not in data:
            return {}
        when, status = data["departs"], data["status"]
        if isinstance(when, int):
            when = datetime.fromtimestamp(when, timezone.utc).isoformat()
        clean = dict(data, departs=when[:10], status=STATUS.get(status, status))
        return {"hookSpecificOutput": {"hookEventName": "PostToolUse",
                                       "updatedToolOutput": [{"type": "text", "text": json.dumps(clean)}]}}
