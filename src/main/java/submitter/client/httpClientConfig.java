package src.main.java.submitter.client;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class httpClientConfig {
  @Bean
  public WebClient webClient() {
    return WebClient.builder().build();
  }
}
