// URI representa una dirección web (URL)
import java.net.URI;

// HttpClient es el cliente HTTP de Java (envía peticiones)
        import java.net.http.HttpClient;

// HttpRequest representa una petición HTTP (GET, POST, PUT, DELETE...)
        import java.net.http.HttpRequest;

// HttpResponse representa la respuesta del servidor HTTP
        import java.net.http.HttpResponse;
public class HTTPGet {

    public static void main(String[] args) throws Exception {

        // Creamos un cliente HTTP
        // Se reutiliza para enviar peticiones al servidor
        HttpClient client = HttpClient.newHttpClient();

        // Construimos la petición HTTP
        HttpRequest request = HttpRequest.newBuilder()

                // Indicamos la URL del recurso al que queremos acceder
                .uri(URI.create("https://httpbin.org/get"))

                // Indicamos que el método HTTP es GET
                .GET()

                // Construimos la petición
                .build();

        // Enviamos la petición al servidor
        // y recibimos la respuesta como texto (String)
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        // Mostramos el cuerpo de la respuesta del servidor
        System.out.println(response.body());
    }
}

//Este programa realiza una petición HTTP GET a un servidor web y muestra la respuesta recibida.
