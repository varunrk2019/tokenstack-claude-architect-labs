package com.tripdesk.mcp;

import io.modelcontextprotocol.server.transport.DefaultServerTransportSecurityValidator;
import java.util.List;
import org.springframework.ai.mcp.customizer.McpServerCustomizer;
import org.springframework.ai.mcp.server.webmvc.transport.WebMvcStreamableServerTransportProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Video 4. "It only runs on my machine" is not protection: any web page open in your browser can send requests
 * to localhost, and Spring AI doesn't check who is asking by default. This does.
 * It is not a sign-in. Before anyone else can reach the server, add one.
 */
@Configuration
public class LocalOnly {

    @Bean
    McpServerCustomizer<WebMvcStreamableServerTransportProvider.Builder> refuseOtherWebsites() {
        return transport -> transport.securityValidator(DefaultServerTransportSecurityValidator.builder()
            .allowedOrigins(List.of("http://localhost:*", "http://127.0.0.1:*"))   // the web page that asks
            .allowedHosts(List.of("localhost:*", "127.0.0.1:*"))                   // the name it used for us
            .build());
    }
}
