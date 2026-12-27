"""./check 8"""
import json
import tempfile
import unittest

import lab08
from lab08 import BOUNDARY, UNITS, found, gate
from standin import StandIn, say


def saved(**result):
    path = tempfile.mktemp(suffix=".json")
    with open(path, "w") as f:
        json.dump(result, f)
    return path


def good(*findings):
    return saved(subtype="success", is_error=False, structured_output={"findings": list(findings)})


class Gate(unittest.TestCase):
    def code(self, *paths):
        return gate.verdict(list(paths))[0]

    def test_a_clean_review_passes(self):
        self.assertEqual(0, self.code(good()))

    def test_a_blocker_stops(self):
        self.assertEqual(1, self.code(good(BOUNDARY, UNITS)))

    def test_no_answer_is_not_a_pass(self):
        self.assertEqual(2, self.code("no-such-file.json"))
        self.assertEqual(2, self.code(saved(subtype="success", is_error=False)))

    def test_one_failed_pass_spoils_the_whole_review(self):
        self.assertEqual(2, self.code(good(), saved(subtype="error_max_budget_usd", is_error=True, errors=["budget"])))

    def test_the_same_finding_counts_once(self):
        self.assertEqual(1, len(gate.verdict([good(BOUNDARY), good(BOUNDARY)])[2]))


class RealRuns(unittest.TestCase):
    def start(self, *script):
        api = StandIn({"main": list(script)})
        self.addCleanup(api.close)
        return api

    def test_running_out_of_turns_is_not_a_pass(self):
        result = lab08.out_of_turns(self.start(*lab08.LOOKS_FOREVER))
        self.assertEqual(2, gate.verdict([result])[0])

    def test_the_reviewer_can_only_read_and_knows_the_rules(self):
        api = self.start(found(), say("done"))
        lab08.review("Review this change.", lab08.FILES, api)
        sent = api.requests[0][1]
        self.assertEqual([], [t["name"] for t in sent["tools"] if t["name"] in ("Bash", "Edit", "Write")])
        self.assertIn("Skip:", json.dumps(sent["system"]), "the review rules never reached Claude")


if __name__ == "__main__":
    unittest.main()
