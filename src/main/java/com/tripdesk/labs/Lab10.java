package com.tripdesk.labs;

import com.tripdesk.context.CaseFacts;
import com.tripdesk.context.Findings;
import com.tripdesk.context.Findings.Finding;
import com.tripdesk.context.Manifest;
import com.tripdesk.context.ReviewPlan;
import com.tripdesk.context.ReviewPlan.Checked;
import com.tripdesk.context.SlidingWindow;
import com.tripdesk.context.SlidingWindow.Turn;
import com.tripdesk.context.Trim;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lab 10: what does Claude still get after 40 messages? No model is called here. We look at what our code would send. */
public class Lab10 {

    static final List<String> NEEDED = List.of("bookingId", "status", "amountPaise", "travelDate", "refundableUntil");

    public static void main(String[] args) throws IOException {
        List<Turn> chat = longChat();
        List<Turn> window = SlidingWindow.lastQuestions(chat, 3);
        String facts = new CaseFacts().put("booking", "TD-1042").put("refund promised", "18,450 rupees").put("by", "Friday 8 January 2027").toPrompt();
        System.out.println("1. The promised amount, after " + chat.size() + " entries in the chat");
        System.out.println("   last 3 questions only:   " + (text(window).contains("18,450") ? "still there" : "GONE"));
        System.out.println("   plus the case facts:     " + ((text(window) + facts).contains("18,450") ? "still there" : "GONE"));

        Map<String, Object> full = fullBooking();
        int before = full.toString().length();
        Map<String, Object> small = Trim.keep(full, NEEDED);
        System.out.println("\n2. One booking lookup");
        System.out.printf("   %d fields, %,d characters  ->  %d fields, %d characters%n", full.size(), before, small.size(), small.toString().length());

        List<Checked> checked = checkedInvoices();
        System.out.printf("%n3. %,d checked invoices, %.0f%% right%n", checked.size(), 100 * ReviewPlan.accuracy(checked));
        ReviewPlan.accuracyByType(checked).forEach((type, a) -> {
            var from = ReviewPlan.trustFrom(ReviewPlan.byType(checked).get(type), 0.98);
            System.out.printf("   %-12s %.0f%% right   %s%n", type, 100 * a,
                from.isPresent() ? "skip the check from " + from.getAsDouble() : "a person checks all of them");
        });

        System.out.println("\n4. What two helpers found");
        Findings.report(findings()).forEach(l -> System.out.println("   " + l));

        Path folder = Files.createTempDirectory("tripdesk-explore");
        String[] jobs = {"refund-flow", "payment-calls", "old-tests"};
        new Manifest(folder, jobs).finished("refund-flow", "Starts in RefundTool.java");
        System.out.println("\n5. The computer restarts after the first of three jobs");
        System.out.println("   still to do: " + new Manifest(folder, jobs).stillToDo());
    }

    static String text(List<Turn> turns) {
        return String.join("\n", turns.stream().map(Turn::text).toList());
    }

    /** Ten questions. The promise is made in the first one. */
    public static List<Turn> longChat() {
        List<Turn> chat = new ArrayList<>();
        chat.add(new Turn("user", "You owe me 18,450 rupees for TD-1042. I was promised it by Friday."));
        chat.add(new Turn("assistant", "Noted: 18,450 rupees, by Friday 8 January."));
        for (int i = 2; i <= 10; i++) {
            chat.add(new Turn("user", "Question " + i + " about my trip"));
            chat.add(new Turn("thinking", "..."));
            chat.add(new Turn("tool_call", "getBooking TD-1042"));
            chat.add(new Turn("tool_result", "status: CANCELLED"));
            chat.add(new Turn("assistant", "Answer " + i));
        }
        return chat;
    }

    static Map<String, Object> fullBooking() {
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("bookingId", "TD-1042");
        b.put("status", "CANCELLED");
        b.put("amountPaise", 1_845_000);
        b.put("travelDate", "2027-01-20");
        b.put("refundableUntil", "2027-01-13");
        for (int i = 1; i <= 37; i++) b.put("internalField" + i, "value the refund never uses");
        return b;
    }

    /** 900 printed, 891 right. 100 handwritten, 69 right. */
    public static List<Checked> checkedInvoices() {
        List<Checked> all = new ArrayList<>();
        add(all, "printed", 0.95, 800, 796);
        add(all, "printed", 0.80, 100, 95);
        add(all, "handwritten", 0.95, 50, 42);
        add(all, "handwritten", 0.60, 50, 27);
        return all;
    }

    private static void add(List<Checked> all, String type, double sure, int count, int right) {
        for (int i = 0; i < count; i++) all.add(new Checked(type, sure, i < right));
    }

    public static List<Finding> findings() {
        return List.of(
            new Finding("Room price", "4,500 rupees", "supplier price list", LocalDate.of(2026, 3, 1)),
            new Finding("Free cancellation", "until 7 days before", "supplier website", LocalDate.of(2026, 12, 20)),
            new Finding("Room price", "5,200 rupees", "supplier email", LocalDate.of(2026, 12, 18)),
            new Finding("Free cancellation", "until 14 days before", "signed contract", LocalDate.of(2026, 12, 15)));
    }
}
