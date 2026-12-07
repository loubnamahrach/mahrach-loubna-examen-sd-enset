package ma.enset.bank.chatbot;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.JsonValue;
import com.anthropic.models.beta.messages.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Assistant conversationnel : boucle d'appel au modèle de langage, les outils
 * étant ceux publiés par les serveurs MCP des services métier.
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
    private static final int MAX_TOOL_ROUNDS = 8;

    private final McpToolRegistry registry;
    private final String model;
    private final Map<String, List<BetaMessageParam>> conversations = new ConcurrentHashMap<>();
    private volatile AnthropicClient client;

    public AssistantService(McpToolRegistry registry, @Value("${chatbot.model:claude-opus-5-5}") String model) {
        this.registry = registry;
        this.model = model;
    }

    public record ChatResponse(String conversationId, String answer, List<String> toolsUsed) {
    }

    public ChatResponse chat(String conversationId, String userMessage) {
        String id = conversationId == null || conversationId.isBlank() ? UUID.randomUUID().toString() : conversationId;
        List<BetaMessageParam> history = conversations.computeIfAbsent(id, k -> new ArrayList<>());
        List<String> toolsUsed = new ArrayList<>();

        synchronized (history) {
            history.add(BetaMessageParam.ofUser(userMessage));
            List<BetaTool> tools = toolDefinitions();

            for (int round = 0; round < MAX_TOOL_ROUNDS; round++) {
                MessageCreateParams.Builder params = MessageCreateParams.builder()
                        .model(model)
                        .maxTokens(16000L)
                        .system(SYSTEM_PROMPT)
                        .addBeta("server-side-fallback-2026-07-01")
                        .fallbacksDefault()
                        .messages(history);
                tools.forEach(params::addTool);

                BetaMessage response = client().beta().messages().create(params.build());
                history.add(response.toParam());

                BetaStopReason stop = response.stopReason().orElse(BetaStopReason.END_TURN);
                if (BetaStopReason.REFUSAL.equals(stop)) {
                    return new ChatResponse(id, "Je ne peux pas répondre à cette demande.", toolsUsed);
                }
                if (!BetaStopReason.TOOL_USE.equals(stop)) {
                    return new ChatResponse(id, text(response), toolsUsed);
                }

                List<BetaContentBlockParam> results = new ArrayList<>();
                for (BetaContentBlock block : response.content()) {
                    block.toolUse().ifPresent(toolUse -> {
                        toolsUsed.add(toolUse.name());
                        results.add(BetaContentBlockParam.ofToolResult(runTool(toolUse)));
                    });
                }
                history.add(BetaMessageParam.ofUserOfContentBlockParams(results));
            }
            return new ChatResponse(id, "La demande n'a pas pu aboutir. Merci de la reformuler.", toolsUsed);
        }
    }

    public void reset(String conversationId) {
        conversations.remove(conversationId);
    }

    @SuppressWarnings("unchecked")
    private BetaToolResultBlockParam runTool(BetaToolUseBlock toolUse) {
        BetaToolResultBlockParam.Builder result = BetaToolResultBlockParam.builder().toolUseId(toolUse.id());
        try {
            Map<String, Object> args = toolUse._input().convert(Map.class);
            McpToolRegistry.ToolResult r = registry.call(toolUse.name(), args == null ? Map.of() : args);
            return result.content(r.content()).isError(r.error()).build();
        } catch (Exception e) {
            log.warn("Échec de l'outil {} : {}", toolUse.name(), e.getMessage());
            return result.content("Erreur : " + e.getMessage()).isError(true).build();
        }
    }

    private List<BetaTool> toolDefinitions() {
        return registry.tools().stream().map(t -> {
            BetaTool.InputSchema.Properties.Builder props = BetaTool.InputSchema.Properties.builder();
            var schema = t.tool().inputSchema();
            if (schema != null && schema.properties() != null) {
                schema.properties().forEach((k, v) -> props.putAdditionalProperty(k, JsonValue.from(v)));
            }
            BetaTool.InputSchema.Builder input = BetaTool.InputSchema.builder().properties(props.build());
            if (schema != null && schema.required() != null) {
                input.required(schema.required());
            }
            return BetaTool.builder()
                    .name(t.tool().name())
                    .description(Objects.requireNonNullElse(t.tool().description(), t.tool().name()))
                    .inputSchema(input.build())
                    .build();
        }).toList();
    }

    private static String text(BetaMessage message) {
        StringBuilder sb = new StringBuilder();
        message.content().forEach(b -> b.text().ifPresent(t -> sb.append(t.text())));
        return sb.toString().trim();
    }

    private AnthropicClient client() {
        if (client == null) {
            synchronized (this) {
                if (client == null) {
                    client = AnthropicOkHttpClient.fromEnv();
                }
            }
        }
        return client;
    }
}
