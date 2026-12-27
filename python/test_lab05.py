"""./check 5"""
import asyncio
import json
import unittest

import desk_tools
import lab05
from standin import StandIn


def answer(result):
    return json.loads(result["content"][0]["text"])


class Agents(unittest.TestCase):
    def test_each_agent_has_only_its_own_tool(self):
        for name, agent in lab05.AGENTS.items():
            self.assertEqual(1, len(agent.tools or []), f"{name} should have exactly one tool")

    def test_descriptions_say_what_to_pass(self):
        for name in ("bookings", "alternatives"):
            self.assertIn("date", lab05.AGENTS[name].description, f"{name}: tell the coordinator to pass the date")

    def test_every_agent_knows_when_to_stop_and_reports_gaps(self):
        for name, agent in lab05.AGENTS.items():
            self.assertIn("MISSING:", agent.prompt, f"{name} needs a reply format that names what is missing")


class Errors(unittest.IsolatedAsyncioTestCase):
    async def test_a_timeout_says_what_was_tried_and_what_was_found(self):
        result = await desk_tools.find_other_trips.handler({"date": "2027-01-15"})
        self.assertTrue(result.get("is_error"))
        try:
            detail = answer(result)
        except ValueError:
            self.fail("the error is only text: " + result["content"][0]["text"])
        self.assertEqual("timeout", detail["failure"])
        self.assertEqual("PartnerB", detail["tried"]["partner"])
        self.assertEqual("TRIP-KOCHI-02", detail["partial_results"][0]["trip_id"])
        self.assertTrue(detail["options"])

    async def test_no_bookings_is_an_answer_not_an_error(self):
        result = await desk_tools.find_bookings.handler({"city": "Kochi", "date": "2027-01-15"})
        self.assertFalse(result.get("is_error"))
        self.assertEqual([], answer(result)["bookings"])


class Desk(unittest.IsolatedAsyncioTestCase):
    async def run_desk(self, mode):
        api = StandIn(lab05.scripts(mode))
        self.addCleanup(api.close)
        return (*await lab05.run(lab05.QUESTION, lab05.options(api.env()), show=lambda *a: None), api)

    async def test_at_once_beats_one_by_one(self):
        _, together, calls, _ = await self.run_desk("")
        _, in_turn, _, _ = await self.run_desk("--one-by-one")
        self.assertEqual(3, len(calls))
        self.assertLess(together, in_turn)

    async def test_an_agent_sees_only_what_it_was_given(self):
        *_, api = await self.run_desk("")
        seen = json.dumps([b["messages"] for who, b in api.requests if who == "You find affected bookings"])
        self.assertIn("Travel date: 2027-01-15", seen)
        self.assertNotIn("what do we owe", seen)


if __name__ == "__main__":
    unittest.main()
