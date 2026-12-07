package ma.enset.bank.chatbot;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Découvre les outils exposés par les serveurs MCP (beneficiary-service, transfer-service)
 * et route les appels d'outils vers le bon serveur.
 */
@Slf4j
@Component
public class McpToolRegistry {

    private final List<McpSyncClient> clients;

    public McpToolRegistry(List<McpSyncClient> clients) {
        this.clients = clients;
    }

    public record DiscoveredTool(String server, McpSchema.Tool tool, McpSyncClient client) {
    }

    public List<DiscoveredTool> tools() {
        List<DiscoveredTool> result = new ArrayList<>();
        for (McpSyncClient client : clients) {
            try {
                if (!client.isInitialized()) {
                    client.initialize();
                }
                String server = client.getServerInfo() != null ? client.getServerInfo().name() : "mcp";
                client.listTools().tools().forEach(t -> result.add(new DiscoveredTool(server, t, client)));
            } catch (Exception e) {
                log.warn("Serveur MCP indisponible : {}", e.getMessage());
            }
        }
        return result;
    }

    public ToolResult call(String toolName, Map<String, Object> arguments) {
        Optional<DiscoveredTool> target = tools().stream()
                .filter(t -> t.tool().name().equals(toolName))
                .findFirst();
        if (target.isEmpty()) {
            return new ToolResult("Outil inconnu : " + toolName, true);
        }
        McpSchema.CallToolResult result = target.get().client()
                .callTool(new McpSchema.CallToolRequest(toolName, arguments));
        String text = result.content().stream()
                .map(c -> c instanceof McpSchema.TextContent tc ? tc.text() : c.toString())
                .collect(Collectors.joining("\n"));
        return new ToolResult(text, Boolean.TRUE.equals(result.isError()));
    }

    public record ToolResult(String content, boolean error) {
    }
}
