import java.net.URI;
import java.net.http.*;
import java.time.Duration;

/** Read-only audit of the running tournament API. Run with Java 21 source-file mode. */
public class TournamentAudit {
    public static void main(String[] args) throws Exception {
        var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var base = URI.create("http://127.0.0.1:8035/api/v1/tournaments");
        var first = request(client, URI.create(base + "?page=0&size=1&sort=name"), 200);
        long total = first.headers().firstValueAsLong("X-Total-Elements").orElseThrow();
        long pages = first.headers().firstValueAsLong("X-Total-Pages").orElseThrow();
        if (total != pages) throw new AssertionError("Inconsistent totals for page size one");
        System.out.println("Tournaments: " + total);
        System.out.println(first.body());
        request(client, URI.create(base + "?page=-1"), 400);
        request(client, URI.create(base + "/99999999"), 404);
    }

    private static HttpResponse<String> request(HttpClient client, URI uri, int expected) throws Exception {
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15)).GET().build();
        var result = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println(uri + " -> " + result.statusCode());
        if (result.statusCode() != expected) throw new AssertionError(result.body());
        return result;
    }
}
