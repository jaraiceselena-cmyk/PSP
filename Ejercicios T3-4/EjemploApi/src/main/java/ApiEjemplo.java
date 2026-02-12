// URI representa una dirección web (URL)
import java.net.URI;

// Importamos todas las clases necesarias para trabajar con HTTP en Java
        import java.net.http.*;

public class ApiEjemplo {

    public static void main(String[] args) throws Exception {

        // Creamos un cliente HTTP
        // Este objeto se encarga de enviar peticiones HTTP a servidores web
        HttpClient client = HttpClient.newHttpClient();

        // Creamos la petición HTTP
        HttpRequest request = HttpRequest.newBuilder()

                // Indicamos la URL del recurso al que queremos acceder
                .uri(URI.create("https://httpbin.org/get"))

                // Indicamos que el método HTTP es GET
                .GET()

                // Construimos la petición
                .build();

        // Enviamos la petición al servidor
        // El servidor responde y guardamos la respuesta como texto (String)
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        // Mostramos por pantalla el cuerpo de la respuesta HTTP
        System.out.println(response.body());
    }
}

