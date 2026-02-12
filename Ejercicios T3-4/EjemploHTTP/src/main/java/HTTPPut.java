import java.net.URI;
        import java.net.http.*;

public class HTTPPut {

    public static void main(String[] args) throws Exception {

        HttpClient client = HttpClient.newHttpClient();

        String datos = "nombre=Ana&edad=23";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/put"))
                .header("Content-Type", "application/x-www-form-urlencoded")

                // PUT en lugar de POST
                .PUT(HttpRequest.BodyPublishers.ofString(datos))

                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println(response.body());
    }
}
