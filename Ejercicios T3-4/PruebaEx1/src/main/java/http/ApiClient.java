package http;

// Para representar URLs
import java.net.URI;

// Clases del cliente HTTP
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// Clase para consumir una API HTTP
public class ApiClient {

    // Realiza una petición HTTP GET
    public static void callApi() throws Exception {

        // Creamos el cliente HTTP
        HttpClient client = HttpClient.newHttpClient();

        // Construimos la petición GET
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/get"))
                .GET()
                .build();

        // Enviamos la petición y obtenemos la respuesta
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        // Mostramos el código HTTP
        System.out.println("HTTP Status: " + response.statusCode());

        // Mostramos la respuesta
        System.out.println(response.body());
    }
}
