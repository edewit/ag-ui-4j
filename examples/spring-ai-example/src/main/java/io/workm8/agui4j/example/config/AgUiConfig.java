package io.workm8.agui4j.example.config;

import io.workm8.agui4j.core.exception.AGUIException;
import io.workm8.agui4j.core.state.State;
import io.workm8.agui4j.example.tools.AsciiTool;
import io.workm8.agui4j.example.tools.WeatherRequest;
import io.workm8.agui4j.example.tools.WeatherTool;
import io.workm8.agui4j.spring.ai.SpringAIAgent;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AgUiConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public SpringAIAgent agent(final AsciiTool asciiTool) throws AGUIException {
        var ollama = OllamaChatModel.builder()
            .defaultOptions(OllamaOptions.builder()
                .model("qwen2:0.5b")
                .build()
            )
            .ollamaApi(OllamaApi.builder()
                .baseUrl("http://localhost:11434")
                .build()
            )
            .build();

        ChatMemory chatMemory = MessageWindowChatMemory.builder()
            .chatMemoryRepository(new InMemoryChatMemoryRepository())
            .maxMessages(10)
            .build();

        var state = new State();

        ToolCallback toolCallback = FunctionToolCallback
            .builder("weatherTool", new WeatherTool())
            .description("Get the weather in location")
            .inputType(WeatherRequest.class)
            .build();

        return SpringAIAgent.builder()
            .agentId("1")
            .chatMemory(chatMemory)
            .chatModel(ollama)
            .systemMessage("You are a helpful AI assistant, called Moira.")
            .state(state)
            .toolCallback(toolCallback)
            .tool(asciiTool)
            .build();
    }
}
