package ma.enset.bank.chatbot;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final AssistantService assistant;
    private final McpToolRegistry registry;

    public ChatController(AssistantService assistant, McpToolRegistry registry) {
        this.assistant = assistant;
        this.registry = registry;
    }

    public record ChatRequest(String conversationId, String message) {
    }

    @PostMapping
    public ResponseEntity<?> chat(@RequestBody ChatRequest request) {
        if (request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "La question est vide"));
        }
        try {
            return ResponseEntity.ok(assistant.chat(request.conversationId(), request.message()));
        } catch (Exception e) {
            return ResponseEntity.status(503).body(Map.of("message", "Assistant indisponible : " + e.getMessage()));
        }
    }

    @DeleteMapping("/{conversationId}")
    public void reset(@PathVariable String conversationId) {
        assistant.reset(conversationId);
    }

    /**
     * Liste des outils découverts via MCP sur les services métier.
     */
    @GetMapping("/tools")
    public List<Map<String, String>> tools() {
        return registry.tools().stream()
                .map(t -> Map.of("server", t.server(), "name", t.tool().name(),
                        "description", String.valueOf(t.tool().description())))
                .toList();
    }

    /**
     * Appel direct d'un outil MCP (utile pour les tests sans modèle de langage).
     */
    @PostMapping("/tools/{name}")
    public McpToolRegistry.ToolResult callTool(@PathVariable String name, @RequestBody(required = false) Map<String, Object> args) {
        return registry.call(name, args == null ? Map.of() : args);
    }
}
