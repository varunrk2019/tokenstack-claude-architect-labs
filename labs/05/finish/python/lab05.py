"""Lab 5: a storm closes Goa airport. One coordinator, three subagents.

python lab05.py                 three subagents at once
python lab05.py --one-by-one    the same three, one after another
python lab05.py --vague         the coordinator forgets to pass on the facts
Add --live to use Claude, on your own API credit.
"""
import asyncio
import json
import sys
import time

from claude_agent_sdk import (AgentDefinition, AssistantMessage, ClaudeAgentOptions, ResultMessage,
                              ToolResultBlock, ToolUseBlock, UserMessage, query)

import desk_tools
from standin import StandIn, call, say

QUESTION = ("A storm has closed Goa airport on 2027-01-15. Which of our bookings are affected, "
            "what other trips can we offer, and what do we owe these customers?")

COORDINATOR = """You run TripDesk's disruption desk. The goal: a report a support lead can act on today.
Decide which of your agents this question needs. A question about the policy alone needs only one.
Agents see nothing of this conversation, so put every fact they need in the prompt you give them:
the city, the date, and any findings from another agent.
When their jobs don't depend on each other, start them in the same reply, and wait for all of them.
Check the answers against the question. If something is missing, ask one agent again, with a precise question.
In the report, give the source of each fact, and say plainly what could not be checked."""

FORMAT = """
Reply in this format, then stop:
FOUND: the facts, each with its source
MISSING: what you could not check, what you tried, and what could be tried next. Write "nothing" if nothing."""

AGENTS = {
    "bookings": AgentDefinition(
        description="Finds our bookings hit by a disruption. Give it the exact city and the travel date.",
        prompt="You find affected bookings. An empty list is a real answer: report it as none." + FORMAT,
        tools=["mcp__desk__find_bookings"]),
    "alternatives": AgentDefinition(
        description="Finds other trips we could offer. Give it the travel date and the kind of trip.",
        prompt="You find other trips. If a tool fails, pass on its partial results and what it tried." + FORMAT,
        tools=["mcp__desk__find_other_trips"]),
    "policy": AgentDefinition(
        description="Looks up what TripDesk owes a customer. Tell it who cancelled: us or the customer.",
        prompt="You look up our policy and quote the section you used." + FORMAT,
        tools=["mcp__desk__read_policy"]),
}


def options(env=None):
    return ClaudeAgentOptions(
        system_prompt=COORDINATOR, agents=AGENTS, mcp_servers={"desk": desk_tools.server()},
        tools=["Agent"],                            # of Claude Code's own tools, only this one
        allowed_tools=["Agent", "mcp__desk__*"],    # run these without asking
        setting_sources=[], model="claude-sonnet-5-6", max_turns=12, env=env or {})


async def run(question, opts, show=print):
    """Runs the desk and returns (final text, seconds, the subagent calls in order)."""
    start, names, calls, final = time.monotonic(), {}, [], ""
    async for message in query(prompt=question, options=opts):
        inside = getattr(message, "parent_tool_use_id", None)
        now = f"{time.monotonic() - start:5.1f}s"
        for block in getattr(message, "content", None) or []:
            if isinstance(message, AssistantMessage) and isinstance(block, ToolUseBlock) and not inside \
                    and block.name in ("Agent", "Task"):    # Task is the older name
                names[block.id] = block.input["subagent_type"]
                calls.append(block.input)
                show(f"{now}  start   {names[block.id]}")
            if isinstance(message, UserMessage) and isinstance(block, ToolResultBlock) and block.tool_use_id in names:
                show(f"{now}  report  {names[block.tool_use_id]}")
        if isinstance(message, ResultMessage):
            final = message.result or message.subtype
    return final, time.monotonic() - start, calls


# ---- offline: replies written in advance. The tools, the SDK and the timing are real. ----

FACTS = {"bookings": "City: Goa. Travel date: 2027-01-15. The airport is closed that day. List our affected bookings.",
         "alternatives": "Travel date: 2027-01-15. Goa is closed. Find other beach trips we could offer.",
         "policy": "TripDesk cancels these trips because the airport is closed. What do we owe the customer?"}


def agent_call(name, prompt):
    return "Agent", {"subagent_type": name, "description": f"Check {name}", "prompt": prompt,
                     "run_in_background": False}


def scripts(mode):
    prompts = {"bookings": "Check the bookings.", "alternatives": "Check the alternatives.",
               "policy": "Check the policy."} if mode == "--vague" else FACTS
    calls = [agent_call(n, p) for n, p in prompts.items()]
    main = [call(c) for c in calls] if mode == "--one-by-one" else [call(*calls)]
    report = """Goa, 15 January 2027

Affected: BK-2001 (2 travellers) and BK-2002 (4 travellers). [bookings lookup]
We owe: a full refund or another trip, the customer chooses. [refund-policy.md, section 3]
Can offer: Kochi, 5 seats left, 19,500 rupees each. [PartnerA]

Not checked: PartnerB. It timed out twice, so there may be more trips.
Note: 6 travellers, 5 seats. Kochi alone can't take everyone."""
    return {"main": main + [say(report)],
            "You find affected bookings": [
                call(("mcp__desk__find_bookings", {"city": "Goa", "date": "2027-01-15"})),
                say("FOUND: BK-2001 (2 travellers), BK-2002 (4 travellers). Source: bookings lookup.\nMISSING: nothing")],
            "You find other trips": [
                call(("mcp__desk__find_other_trips", {"date": "2027-01-15"})),
                say("FOUND: TRIP-KOCHI-02, 5 seats, 19500 rupees. Source: PartnerA.\n"
                    "MISSING: PartnerB timed out, 2 attempts. Could be tried again in a few minutes.")],
            "You look up our policy": [
                call(("mcp__desk__read_policy", {})),
                say("FOUND: full refund or another trip, customer chooses. Source: refund-policy.md, section 3.\n"
                    "MISSING: nothing")]}


async def main(args):
    mode = next((a for a in args if a in ("--one-by-one", "--vague")), "")
    if "--live" in args:
        final, seconds, calls = await run(QUESTION, options())
        print(f"\n{final}\n\n{len(calls)} subagent calls, {seconds:.1f} seconds")
        return
    print("OFFLINE: the agents' words were written in advance. The tools, the SDK and the timing are real.\n")
    api = StandIn(scripts(mode))
    try:
        final, seconds, calls = await run(QUESTION, options(api.env()))
        if mode == "--vague":
            print("\nWhat the bookings agent was sent, word for word:\n")
            print("  " + api.first_message_to("You find affected bookings").strip().splitlines()[-1])
            print("\nNo city. No date. The coordinator knew both.")
        else:
            print(f"\n{final}\n\n{len(calls)} subagent calls, {seconds:.1f} seconds")
    finally:
        api.close()


if __name__ == "__main__":
    asyncio.run(main(sys.argv[1:]))
