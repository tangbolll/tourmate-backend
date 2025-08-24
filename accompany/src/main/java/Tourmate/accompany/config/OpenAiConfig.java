package Tourmate.accompany.config;

import com.theokanning.openai.OpenAiService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAiConfig {

    @Bean
    public OpenAiService openAiService() {
        String apiKey = "REDACTED_OPENAI_API_KEY"; // OpenAI API 키
        return new OpenAiService(apiKey);
    }
}