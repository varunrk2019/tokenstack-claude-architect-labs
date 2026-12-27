"""./check 6"""
import unittest

import lab06
import refund_desk as desk
from lab06 import name
from standin import StandIn, call, say


class Refunds(unittest.IsolatedAsyncioTestCase):
    def setUp(self):
        desk.paid_out.clear(), desk.handed_over.clear()

    async def play(self, *steps, rules=None):
        """Plays the assistant's steps, and returns everything the tools and rules answered."""
        api, seen = StandIn({"main": [call(s) for s in steps] + [say("done")]}), []
        try:
            await lab06.run("go", lab06.options(rules or desk.Rules(), api.env()), show=seen.append)
        finally:
            api.close()
        return "\n".join(seen)

    find = (name("find_customer"), {"name_or_email": "Arjun Rao"})

    def refund(self, amount, booking="BK-2002"):
        return name("refund"), {"booking_id": booking, "amount_rupees": amount}

    async def test_no_refund_before_the_customer_is_identified(self):
        seen = await self.play(self.refund(5000))
        self.assertEqual([], desk.paid_out)
        self.assertIn("find_customer", seen, "tell the agent what to do instead")

    async def test_two_people_with_one_name_is_not_identified(self):
        await self.play((name("find_customer"), {"name_or_email": "Priya Nair"}), self.refund(5000, "BK-1042"))
        self.assertEqual([], desk.paid_out)

    async def test_a_small_refund_goes_through(self):
        await self.play(self.find, self.refund(5000))
        self.assertEqual([("BK-2002", 5000)], desk.paid_out)

    async def test_a_large_refund_goes_to_a_person(self):
        seen = await self.play(self.find, self.refund(74000))
        self.assertEqual([], desk.paid_out)
        self.assertIn("hand_to_person", seen)

    async def test_small_refunds_cannot_add_up_past_the_limit(self):
        await self.play(self.find, self.refund(15000), self.refund(15000))
        self.assertEqual([("BK-2002", 15000)], desk.paid_out)

    async def test_a_broken_guard_blocks(self):
        await self.play(self.find, self.refund(5000), rules=lab06.Buggy())
        self.assertEqual([], desk.paid_out)

    async def test_dates_and_codes_are_readable(self):
        seen = await self.play((name("get_booking"), {"booking_id": "BK-2002"}))
        self.assertIn("2027-01-15", seen)
        self.assertIn("CONFIRMED", seen)
        self.assertNotIn("1800000000", seen)


if __name__ == "__main__":
    unittest.main()
