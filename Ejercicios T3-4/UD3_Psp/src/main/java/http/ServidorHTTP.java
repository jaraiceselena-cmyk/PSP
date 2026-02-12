import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.time.LocalDateTime;

public class ServidorHTTP {

    public static void main(String[] args) throws IOException {

        // Crear servidor en el puerto 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Ruta /
        server.createContext("/", exchange -> {
            String respuesta = "<html><body><h1>Bienvenido al servidor HTTP</h1></body></html>";
            enviarRespuesta(exchange, 200, respuesta);
        });

        // Ruta /hora
        server.createContext("/hora", exchange -> {
            String respuesta = "Fecha y hora actual: " + LocalDateTime.now();
            enviarRespuesta(exchange, 200, respuesta);
        });

        // Ruta /info
        server.createContext("/info", exchange -> {
            String respuesta = "Equipo: " + System.getenv("COMPUTERNAME")
                    + "\nSistema Operativo: " + System.getProperty("os.name");
            enviarRespuesta(exchange, 200, respuesta);
        });

        // Manejo de peticiones concurrentes
        server.setExecutor(null); // usa un pool de hilos por defecto
        server.start();

        System.out.println("Servidor HTTP iniciado en http://localhost:8080");
    }

    // Método para enviar respuestas HTTP
    private static void enviarRespuesta(HttpExchange exchange, int codigo, String texto) throws IOException {
        exchange.sendResponseHeaders(codigo, texto.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(texto.getBytes());
        os.close();
    }
}
