package co.remiges.tech.emailservice;

import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import org.jboss.logging.Logger;

public class EmailService {

    private static final Logger LOG = Logger.getLogger(EmailService.class);

    public EmailResponse sendEmailWithoutProxy(String recipient, String subject, String content, String apiKey, String apiUrl) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Content-Type", "application/json")
                    .header("api_key", apiKey)
                    .POST(BodyPublishers.ofString(createEmailPayload(recipient, subject, content)))
                    .build();

            HttpResponse<String> response = client.send(request, BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 202) {
                LOG.info("Email sent successfully.");
                return new EmailResponse(true, "");
            } else {
                String errorMessage = "Email failed with status code: " + response.statusCode() + " and error: " + response.body();
                LOG.error(errorMessage);
                return new EmailResponse(false, errorMessage);
            }
        } catch (Exception e) {
            String errorMessage = "Failed to send email: " + e.getMessage();
            LOG.error(errorMessage, e);
            return new EmailResponse(false, errorMessage);
        }
    }

    public EmailResponse sendEmailWithProxy(String recipient, String subject, String content, String apiKey, String apiUrl, String proxyHost, String proxyPort) {
        try {
            ProxySelector proxySelector = ProxySelector.of(new InetSocketAddress(proxyHost, Integer.parseInt(proxyPort)));
            HttpClient client = HttpClient.newBuilder()
                                          .proxy(proxySelector)
                                          .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Content-Type", "application/json")
                    .header("api_key", apiKey)
                    .POST(BodyPublishers.ofString(createEmailPayload(recipient, subject, content)))
                    .build();

            HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
            LOG.info(response.body());
            if (response.statusCode() == 200 || response.statusCode() == 202) {
                LOG.info("Email sent successfully.");
                return new EmailResponse(true, "");
            } else {
                String errorMessage = "Email failed with status code: " + response.statusCode() + " and error: " + response.body();
                LOG.error(errorMessage);
                return new EmailResponse(false, errorMessage);
            }
        } catch (Exception e) {
            String errorMessage = "Failed to send email: " + e.getMessage();
            LOG.error(errorMessage, e);
            return new EmailResponse(false, errorMessage);
        }
    }

    private String createEmailPayload(String recipient, String subject, String content) {
        return String.format("{\"personalizations\":[{\"recipient\":\"%s\"}],\"from\":{\"fromEmail\":\"bsestarmf@bseindia.com\",\"fromName\":\"BSE StArmf\"},\"subject\":\"%s\",\"content\":\"%s\",\"tags\":\"Bse StArmf\"}", recipient, subject, content);
    }

    public static class EmailResponse {
        private final boolean success;
        private final String errorMessage;

        public EmailResponse(boolean success, String errorMessage) {
            this.success = success;
            this.errorMessage = errorMessage;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
