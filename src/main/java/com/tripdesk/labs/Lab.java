package com.tripdesk.labs;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.tripdesk.offline.StandIn;
import java.util.List;

/** Shared by every lab: free offline mode by default, real Claude with --live. */
public final class Lab {

    public static final String MODEL = "claude-sonnet-5-6";

    private Lab() {}

    public static boolean live(String[] args) {
        return List.of(args).contains("--live");
    }

    public static AnthropicClient client(String[] args, StandIn standIn) {
        if (live(args)) {
            System.out.println("LIVE: calling " + MODEL + ". This uses your API credit.\n");
            return AnthropicOkHttpClient.fromEnv();
        }
        System.out.println("OFFLINE: replies below were written in advance. This is not Claude.\n");
        return AnthropicOkHttpClient.builder().apiKey("offline").baseUrl(standIn.url()).build();
    }
}
