"""TripDesk's data, as tools for the agents. Each lookup takes two seconds, like a slow supplier."""
import asyncio
import json

from claude_agent_sdk import create_sdk_mcp_server, tool

BOOKINGS = [
    {"booking_id": "BK-2001", "city": "Goa", "date": "2027-01-15", "travellers": 2, "paid_rupees": 37000},
    {"booking_id": "BK-2002", "city": "Goa", "date": "2027-01-15", "travellers": 4, "paid_rupees": 74000},
    {"booking_id": "BK-2003", "city": "Manali", "date": "2027-01-15", "travellers": 2, "paid_rupees": 41000},
]
TRIPS = {"PartnerA": [{"trip_id": "TRIP-KOCHI-02", "city": "Kochi", "seats_left": 5, "price_rupees": 19500}]}
POLICY = "If TripDesk cancels, the customer chooses a full refund or another trip. We pay any fee."
SLOW = 2.0


def ok(data):
    return {"content": [{"type": "text", "text": json.dumps(data)}]}


def failed(failure, tried, partial, options):
    """Everything the coordinator needs to choose a next step. Not just 'search unavailable'."""
    detail = {"failure": failure, "tried": tried, "partial_results": partial, "options": options}
    return {"content": [{"type": "text", "text": json.dumps(detail)}], "is_error": True}


async def ask_partner(name):
    await asyncio.sleep(SLOW / 4)
    if name not in TRIPS:
        raise TimeoutError(name)
    return TRIPS[name]


@tool("find_bookings", "Lists bookings for one city on one travel date. An empty list means there are none.",
      {"city": str, "date": str})
async def find_bookings(args):
    await asyncio.sleep(SLOW)
    return ok({"bookings": [b for b in BOOKINGS if b["city"] == args["city"] and b["date"] == args["date"]]})


@tool("find_other_trips", "Lists other beach trips on a date, from both partners.", {"date": str})
async def find_other_trips(args):
    found, silent = [], []
    for partner in ("PartnerA", "PartnerB"):
        for attempt in (1, 2):              # try again here first; the coordinator needn't know
            try:
                found += await ask_partner(partner)
                break
            except TimeoutError:
                if attempt == 2:
                    silent.append(partner)
    if silent:
        return failed("timeout", {"date": args["date"], "partner": silent[0], "attempts": 2}, found,
                      ["use the partial results and say what is missing", "try PartnerB again in a few minutes"])
    return ok({"trips": found})


@tool("read_policy", "Returns TripDesk's rule for trips that we cancel.", {})
async def read_policy(args):
    await asyncio.sleep(SLOW)
    return ok({"policy": POLICY, "source": "refund-policy.md, section 3"})


def server():
    return create_sdk_mcp_server("desk", tools=[find_bookings, find_other_trips, read_policy])
