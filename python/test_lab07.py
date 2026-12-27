"""./check 7"""
import json
import unittest

import lab07


class Setup(unittest.IsolatedAsyncioTestCase):
    @classmethod
    def setUpClass(cls):
        import asyncio
        cls.steps = {label: (loaded, answer, newest) for label, loaded, answer, newest in asyncio.run(lab07.tour())}

    def test_only_the_basics_load_at_the_start(self):
        self.assertEqual(["CLAUDE.md"], self.steps["opens the project"][0], "too much is loaded before any work starts")

    def test_tool_rules_load_with_a_tool_class(self):
        self.assertIn("rules for tools", self.steps["reads a tool class"][0])
        self.assertNotIn("rules for tests", self.steps["reads a tool class"][0])

    def test_test_rules_load_with_a_test(self):
        self.assertIn("rules for tests", self.steps["reads a test"][0])

    def test_the_skill_loads_when_it_is_used(self):
        self.assertIn("skill new-tool", self.steps["uses the skill"][0])
        self.assertNotIn("skill new-tool", self.steps["reads a test"][0])

    def test_env_cannot_be_read(self):
        self.assertTrue(self.steps["tries to read .env"][1].startswith("stopped"), "Claude read your .env file")

    def test_broken_java_is_reported_at_once(self):
        self.assertIn("incompatible types", self.steps["writes broken Java"][2], "nobody told Claude that it doesn't compile")


if __name__ == "__main__":
    unittest.main()
