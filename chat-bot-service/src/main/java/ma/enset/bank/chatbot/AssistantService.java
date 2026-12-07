package ma.enset.bank.chatbot;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Assistant conversationnel : le modèle de langage (API OpenAI) interroge les services
 * métier au moyen des outils publiés par leurs serveurs MCP.
 */
@Slf4j
@Service
public class AssistantService {

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant bancaire de l'application de gestion des bénéficiaires et des virements.
            Tu réponds en français, de manière concise et précise.
            Tu as uniquement accès en lecture aux données, via les outils fournis.
            Utilise toujours les outils pour obtenir les informations avant de répondre ;
            n'invente jamais de bénéficiaire, de virement ou de montant.
            Les montants sont exprimés en dirhams (DH).
            Si l'utilisateur demande une opération d'écriture (créer, modifier, annuler),
            explique qu'elle doit être faite depuis les écrans de l'application.
            """;

    private final McpToolRegistry registry;
    private final ChatClient chatClient;
    private final ChatMemory memory;
    private final String apiKey;

    public AssistantService(McpToolRegistry registry, ChatClient.Builder builder,
                            @Value("${spring.ai.openai.api-key:}") String apiKey) {
        this.registry = registry;
        this.apiKey = apiKey;
        this.memory = MessageWindowChatMemory.builder().maxMessages(20).build();
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .build();
    }

    public record ChatResponse(String conversationId, String answer, List<String> toolsUsed) {
    }

    public ChatResponse chat(String conversationId, String userMessage) {
        if (apiKey == null || apiKey.isBlank() || "non-definie".equals(apiKey)) {
            throw new IllegalStateException("la variable OPENAI_API_KEY n'est pas définie");
        }
        String id = conversationId == null || conversationId.isBlank() ? UUID.randomUUID().toString() : conversationId;
        List<String> toolsUsed = Collections.synchronizedList(new ArrayList<>());

        String answer = chatClient.prompt()
                .user(userMessage)
                .toolCallbacks(toolCallbacks(toolsUsed))
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, id))
                .call()
                .content();
        return new ChatResponse(id, answer == null ? "" : answer.trim(), toolsUsed);
    }

    public void reset(String conversationId) {
        memory.clear(conversationId);
    }

    /**
     * Chaque outil MCP découvert est présenté au modèle comme un outil appelable ;
     * l'exécution est déléguée au serveur MCP correspondant.
     */
    private List<ToolCallback> toolCallbacks(List<String> toolsUsed) {
        return registry.tools().stream()
                .map(t -> (ToolCallback) new McpToolCallback(t, toolsUsed))
                .toList();
    }

    private class McpToolCallback implements ToolCallback {
        private final McpToolRegistry.DiscoveredTool tool;
        private final List<String> toolsUsed;
        private final ToolDefinition definition;

        McpToolCallback(McpToolRegistry.DiscoveredTool tool, List<String> toolsUsed) {
            this.tool = tool;
            this.toolsUsed = toolsUsed;
            this.definition = ToolDefinition.builder()
                    .name(tool.tool().name())
                    .description(Objects.requireNonNullElse(tool.tool().description(), tool.tool().name()))
                    .inputSchema(McpToolRegistry.schemaJson(tool.tool()))
                    .build();
        }

        @Override
        public ToolDefinition getToolDefinition() {
            return definition;
        }

        @Override
        public ToolMetadata getToolMetadata() {
            return ToolMetadata.builder().build();
        }

        @Override
        public String call(String toolInput) {
            toolsUsed.add(definition.name());
            try {
                Map<String, Object> args = McpToolRegistry.parseArguments(toolInput);
                McpToolRegistry.ToolResult r = registry.call(definition.name(), args);
                return r.error() ? "Erreur : " + r.content() : r.content();
            } catch (Exception e) {
                log.warn("Échec de l'outil {} : {}", definition.name(), e.getMessage());
                return "Erreur : " + e.getMessage();
            }
        }

        @Override
        public String call(String toolInput, ToolContext context) {
            return call(toolInput);
        }
    }
}