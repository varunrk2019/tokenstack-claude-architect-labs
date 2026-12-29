package com.tripdesk.labs;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.Tool;
import com.tripdesk.agent.AgentTool;
import com.tripdesk.agent.ToolOutcome;
import com.tripdesk.tools.GetBookingTool;
import com.tripdesk.tools.RefundTool;
import com.tripdesk.tools.SearchTripsTool;
import com.tripdesk.tools.ToolChoiceEval;
import com.tripdesk.tools.VagueTools;
import com.tripdesk.trips.TripStore;
import java.util.List;
import java.util.Map;

/** Lab 3: what Claude sees of your tools, and what it sees when they fail. */
public class Lab03 {

    public static void main(String[] args) {
        if (Lab.live(args)) {
            compareLive();
        } else {
            errors();
        }
    }

    /** No model needed: these are our tools' own answers. */
    static void errors() {
        System.out.println("Our tools, called directly. No model is involved.\n");
        TripStore store = new TripStore();
        AgentTool booking = new GetBookingTool(store);

        show("found", booking.run(Map.of("booking_id", "BK-1042")));
        show("no such booking", booking.run(Map.of("booking_id", "BK-9999")));
        show("wrong format", booking.run(Map.of("booking_id", "1042")));
        store.failNext(1);
        show("one short outage", booking.run(Map.of("booking_id", "BK-1042")));
        store.failNext(9);
        show("long outage", booking.run(Map.of("booking_id", "BK-1042")));
        show("against the rules", new RefundTool().run(Map.of("booking_id", "BK-1044", "amount_rupees", 42_000)));
    }

    static void show(String label, ToolOutcome out) {
        System.out.println(label + "  ->  isError=" + out.isError());
        System.out.println("  " + out.content() + "\n");
    }

    static void compareLive() {
        System.out.println("LIVE: 20 calls to " + Lab.MODEL + ". This uses your API credit.\n");
        AnthropicClient client = AnthropicOkHttpClient.fromEnv();
        TripStore store = new TripStore();
        List<Tool> clear = List.of(new GetBookingTool(store).definition(), new SearchTripsTool(store).definition());

        System.out.println("Vague descriptions:");
        int before = ToolChoiceEval.score(client, Lab.MODEL, VagueTools.all(), Map.of("booking", "get_data", "search", "get_info"));
        System.out.println("Clear descriptions:");
        int after = ToolChoiceEval.score(client, Lab.MODEL, clear, Map.of("booking", "get_booking", "search", "search_trips"));
        System.out.println("\nVague: " + before + " of 10.  Clear: " + after + " of 10.");
    }
}
