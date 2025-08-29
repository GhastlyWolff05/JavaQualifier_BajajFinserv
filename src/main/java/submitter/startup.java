package src.main.java.submitter;

import com.example.submitter.model.GenerateWebhookReq;
import com.example.submitter.model.GenerateWebhookRes;
import com.example.submitter.model.SubmitFinalReq;
import com.example.submitter.util.SqlSelector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class startup implements ApplicationRunner {

  private final WebClient web;

  public StartupRunner(WebClient webClient) {
    this.web = webClient;
  }

  @Value("${app.user.name}")  private String name;
  @Value("${app.user.regNo}") private String regNo;
  @Value("${app.user.email}") private String email;

  @Value("${app.endpoints.generate}") private String generateUrl;
  @Value("${app.endpoints.submit}")   private String submitUrl;

  @Value("${app.db.dialect:postgres}") private String dialect;

  @Override
  public void run(ApplicationArguments args) {
    // Step 1: Generate webhook
    GenerateWebhookReq req = new GenerateWebhookReq(name, regNo, email);
    GenerateWebhookRes res = web.post()
        .uri(generateUrl)
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(req)
        .retrieve()
        .bodyToMono(GenerateWebhookRes.class)
        .block();

    if (res == null || res.webhook() == null || res.accessToken() == null) {
      throw new IllegalStateException("Failed to get webhook/token from generate endpoint");
    }
    String token = res.accessToken();

    // Step 2/3: Choose SQL (Q1 if last two digits odd; Q2 if even)
    String finalSql = SqlSelector.selectSql(regNo, dialect);

    // Step 4: Submit final SQL with Authorization header = token
    SubmitFinalReq submitReq = new SubmitFinalReq(finalSql);
    web.post()
        .uri(submitUrl)
        .header(HttpHeaders.AUTHORIZATION, token)
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(submitReq)
        .retrieve()
        .toBodilessEntity()
        .block();

    System.out.println("Submission complete.");
  }
}
