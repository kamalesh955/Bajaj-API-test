package apitest;

import lombok.Data;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class StartupRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {

        RestTemplate rest = new RestTemplate();

        String generateUrl =
                "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        String body = """
                {
                  "name": "Kamaleshwaran S",
                  "regNo": "22BCE1676",
                  "email": "kamaleshs183@gmail.com"
                }
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(body, headers);

        ResponseEntity<WebhookResponse> resp =
                rest.postForEntity(generateUrl, request, WebhookResponse.class);

        WebhookResponse wr = resp.getBody();

        String finalQuery = """
                SELECT d.DEPARTMENT_NAME,
                       AVG(TIMESTAMPDIFF(YEAR, e.DOB, CURDATE())) AS AVERAGE_AGE,
                       GROUP_CONCAT(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) ORDER BY e.EMP_ID SEPARATOR ', ') AS EMPLOYEE_LIST
                FROM EMPLOYEE e
                JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
                JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID
                WHERE p.AMOUNT > 70000
                GROUP BY d.DEPARTMENT_ID
                ORDER BY d.DEPARTMENT_ID DESC;
                """;

        String submitBody =
                "{ \"finalQuery\": \"" +
                        finalQuery.replace("\n", " ").replace("\"", "\\\"") +
                        "\" }";

        HttpHeaders headers2 = new HttpHeaders();
        headers2.setContentType(MediaType.APPLICATION_JSON);
        headers2.set("Authorization", wr.getAccessToken());

        HttpEntity<String> submitReq = new HttpEntity<>(submitBody, headers2);

        rest.postForEntity(wr.getWebhook(), submitReq, String.class);

        System.out.println("Submitted!");
    }

    @Data
    public static class WebhookResponse {
        private String webhook;
        private String accessToken;
    }
}
