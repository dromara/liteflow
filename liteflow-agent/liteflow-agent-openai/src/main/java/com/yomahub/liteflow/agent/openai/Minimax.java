package com.yomahub.liteflow.agent.openai;

import com.yomahub.liteflow.agent.exception.AgentConfigException;
import io.agentscope.core.model.GenerateOptions;
import io.agentscope.core.model.ModelCreationContext;

import java.util.Map;
import java.util.Set;

public final class Minimax {
    private static final Set<String> EFFORTS = Set.of("low", "medium", "high", "xhigh", "max");

    private Minimax() {}

    /** Starts a new configuration with MiniMax-M3.1-Flash. */
    public static OpenAIProviderSpec of() {
        return of("MiniMax-M3.1-Flash");
    }

    /** Preserves explicitly selected models, including MiniMax-M4, MiniMax-M3 and saved legacy IDs. */
    public static OpenAIProviderSpec of(String modelName) {
        return new OpenAIProviderSpec("minimax", "minimax", modelName, "https://api.minimax.io/v1");
    }

    static ModelCreationContext applyThinkingOptions(String modelName, ModelCreationContext context) {
        if (!"MiniMax-M4".equalsIgnoreCase(modelName) && !"MiniMax-M3.1-Flash".equalsIgnoreCase(modelName)) {
            return context;
        }
        GenerateOptions options = context.component(GenerateOptions.class);
        Map<String, Object> body = options == null || options.getAdditionalBodyParams() == null
                ? Map.of() : options.getAdditionalBodyParams();
        if (Boolean.FALSE.equals(context.getEnableThinking())
                || (body.get("thinking") instanceof Map<?, ?> thinking && "disabled".equals(thinking.get("type")))) {
            throw new AgentConfigException(modelName + " requires adaptive thinking.");
        }
        Object effort = body.getOrDefault("reasoning_effort", options == null ? null : options.getReasoningEffort());
        if (effort == null) {
            return context;
        }
        if (!EFFORTS.contains(effort)) {
            throw new AgentConfigException(modelName + " reasoning effort must be low, medium, high, xhigh or max.");
        }
        if (body.containsKey("reasoning_effort")) {
            return context;
        }
        // AgentScope 2.0.3 clears the typed effort field in its MiniMax formatter.
        GenerateOptions wireOptions = GenerateOptions.builder().additionalBodyParam("reasoning_effort", effort).build();
        return context.toBuilder().component(GenerateOptions.class,
                GenerateOptions.mergeOptions(options, wireOptions)).build();
    }
}
