import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class HTTPPost {

    public static void main(String[] args) throws Exception {

        // Cliente HTTP
        HttpClient client = HttpClient.newHttpClient();

        // Datos que vamos a enviar (formato formulario)
        String datos = "nombre=Ana&edad=22";

        // Petición POST
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/post"))

                // Indicamos el tipo de contenido que enviamos
                .header("Content-Type", "application/x-www-form-urlencoded")

                // Indicamos que el método es POST y enviamos los datos
                .POST(HttpRequest.BodyPublishers.ofString(datos))

                .build();

        // Enviamos la petición y obtenemos la respuesta
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        // Mostramos la respuesta
        System.out.println(response.body());
    }
}
