
// Clase URI: representa direcciones web (URLs)
import java.net.URI;

// Cliente HTTP de Java para enviar peticiones
        import java.net.http.HttpClient;

// Representa una petición HTTP (GET, POST, DELETE, etc.)
        import java.net.http.HttpRequest;

// Representa la respuesta del servidor HTTP
        import java.net.http.HttpResponse;

public class HTTP {

    public static void main(String[] args) throws Exception {

        // Creamos un cliente HTTP
        // Se reutiliza para todas las peticiones
        HttpClient client = HttpClient.newHttpClient();

        // ================= GET =================
        // Informamos por consola que se va a ejecutar una petición GET
        System.out.println("Ejecutando GET");

        // Construimos la petición HTTP GET
        HttpRequest getRequest = HttpRequest.newBuilder()

                // URL del recurso al que hacemos la petición
                .uri(URI.create("https://httpbin.org/get"))

                // Indicamos que el método HTTP es GET
                .GET()

                // Construimos la petición
                .build();

        // Enviamos la petición GET y recibimos la respuesta como texto
        HttpResponse<String> getResponse =
                client.send(getRequest, HttpResponse.BodyHandlers.ofString());

        // Mostramos el código de estado HTTP de la respuesta GET
        System.out.println("GET Status: " + getResponse.statusCode());

        // Mostramos el cuerpo de la respuesta GET
        System.out.println(getResponse.body());

        // ================= POST =================
        // Informamos por consola que se va a ejecutar una petición POST
        System.out.println("\nEjecutando POST");

        // Datos que vamos a enviar en la petición POST
        // Formato application/x-www-form-urlencoded
        String datos = "usuario=admin&rol=profesor";

        // Construimos la petición HTTP POST
        HttpRequest postRequest = HttpRequest.newBuilder()

                // URL del recurso al que enviamos los datos
                .uri(URI.create("https://httpbin.org/post"))

                // Indicamos el tipo de datos que enviamos
                .header("Content-Type", "application/x-www-form-urlencoded")

                // Indicamos que el método es POST y añadimos el cuerpo
                .POST(HttpRequest.BodyPublishers.ofString(datos))

                // Construimos la petición
                .build();

        // Enviamos la petición POST y recibimos la respuesta
        HttpResponse<String> postResponse =
                client.send(postRequest, HttpResponse.BodyHandlers.ofString());

        // Mostramos el código de estado HTTP de la respuesta POST
        System.out.println("POST Status: " + postResponse.statusCode());

        // Mostramos el cuerpo de la respuesta POST
        System.out.println(postResponse.body());

        // ================= DELETE =================
        // Solo ejecutamos DELETE si el POST ha sido correcto (200 OK)
        if (postResponse.statusCode() == 200) {

            // Informamos por consola que se va a ejecutar DELETE
            System.out.println("\nEjecutando DELETE");

            // Construimos la petición HTTP DELETE
            HttpRequest deleteRequest = HttpRequest.newBuilder()

                    // URL del recurso a eliminar
                    .uri(URI.create("https://httpbin.org/delete"))

                    // Indicamos que el método es DELETE
                    .DELETE()

                    // Construimos la petición
                    .build();

            // Enviamos la petición DELETE y recibimos la respuesta
            HttpResponse<String> deleteResponse =
                    client.send(deleteRequest, HttpResponse.BodyHandlers.ofString());

            // Mostramos el código de estado HTTP de la respuesta DELETE
            System.out.println("DELETE Status: " + deleteResponse.statusCode());

            // Mostramos el cuerpo de la respuesta DELETE
            System.out.println(deleteResponse.body());
        }
    }
}
