import java.net.URI;
        import java.net.http.HttpClient;
        import java.net.http.HttpRequest;
        import java.net.http.HttpResponse;

public class HTTP_APIREST {

    public static void main(String[] args) throws Exception {

        // Creamos el cliente HTTP
        HttpClient client = HttpClient.newHttpClient();

        /* ======================
           PETICIÓN GET
           ====================== */

        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/get"))
                .GET()
                .build();

        HttpResponse<String> getResponse =
                client.send(getRequest, HttpResponse.BodyHandlers.ofString());

        System.out.println("GET - Código HTTP: " + getResponse.statusCode());
        System.out.println("GET - Respuesta:");
        System.out.println(getResponse.body());

        /* ======================
           PETICIÓN POST
           ====================== */

        String datos = "nombre=Juan&curso=DAM2";

        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/post"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(datos))
                .build();

        HttpResponse<String> postResponse =
                client.send(postRequest, HttpResponse.BodyHandlers.ofString());

        System.out.println("\nPOST - Respuesta:");
        System.out.println(postResponse.body());
    }
}
