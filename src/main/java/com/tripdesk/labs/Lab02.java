package com.tripdesk.labs;

import com.tripdesk.agent.AgentLoop;
import com.tripdesk.offline.StandIn;
import com.tripdesk.tools.GetBookingTool;
import com.tripdesk.tools.SearchTripsTool;
import com.tripdesk.trips.TripStore;
import java.util.List;

/** Lab 2: an agent that knows when to stop. Try it plain, then with --stuck. */
public class Lab02 {

    static final String SYSTEM = "You help TripDesk customers. Use the tools for facts. Keep answers short.";
    static final String QUESTION = "Is my booking BK-1042 confirmed? And what else do you have in Goa?";

    public static void main(String[] args) {
        boolean stuck = List.of(args).contains("--stuck");
        try (StandIn standIn = stuck ? stuck() : normal()) {
            TripStore store = new TripStore();
            AgentLoop loop = new AgentLoop(Lab.client(args, standIn), Lab.MODEL,
                List.of(new GetBookingTool(store), new SearchTripsTool(store)), 6);

            AgentLoop.Result result = loop.run(SYSTEM, QUESTION);

            System.out.println();
            System.out.println("stopped because: " + result.stoppedBecause() + " (after " + result.turns() + " turns)");
            System.out.println("answer: " + (result.text().isEmpty() ? "(none)" : result.text()));
        }
    }

    static StandIn normal() {
        return new StandIn()
            .then("tool_use", """
                {"type":"text","text":"Let me check that for you."},
                {"type":"tool_use","id":"toolu_1","name":"get_booking","input":{"booking_id":"BK-1042"}},
                {"type":"tool_use","id":"toolu_2","name":"search_trips","input":{"destination":"Goa"}}""")
            .thenText("Yes, BK-1042 is confirmed. The other Goa trip, on 5 March, is sold out.");
    }

    static StandIn stuck() {
        StandIn standIn = new StandIn();
        for (int i = 0; i < 20; i++) standIn.thenTools("search_trips", "{\"destination\":\"Goa\"}");
        return standIn;
    }
}
