import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class RestApiExample {
    public static void main(String[] args) throws IOException, InterruptedException {
        String baseUrl = args.length == 0 ? "http://localhost:8080" : args[0];
        URI endpoint = URI.create(baseUrl).resolve("/api/v1/tournaments");
        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("GET " + endpoint);
            System.out.println("HTTP " + response.statusCode());
            System.out.println(response.body());
        }
    }
}
