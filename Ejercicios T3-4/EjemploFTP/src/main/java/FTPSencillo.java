// Importamos la clase FTPClient de la librería Apache Commons Net
// Esta clase nos permite conectarnos a un servidor FTP
import org.apache.commons.net.ftp.FTPClient;

// Importamos IOException para manejar errores de entrada/salida
import java.io.IOException;

//FTP transfiere archivos usando cliente-servidor.

public class FTPSencillo {

    public static void main(String[] args) {

        // Creamos un objeto FTPClient (cliente FTP)
        FTPClient ftp = new FTPClient();

        try {
            // Nos conectamos al servidor FTP
            // Aquí iría la dirección real del servidor
            ftp.connect("ftp.servidor.com");

            // Iniciamos sesión en el servidor FTP con usuario y contraseña
            ftp.login("usuario", "password");

            // Obtenemos la lista de nombres de archivos del directorio actual
            String[] files = ftp.listNames();

            // Recorremos el array de archivos uno a uno
            for (String file : files) {

                // Mostramos por pantalla el nombre de cada archivo
                System.out.println(file);
            }

            // Cerramos la sesión con el servidor FTP
            ftp.logout();

            // Cerramos la conexión con el servidor FTP
            ftp.disconnect();

        } catch (IOException e) {
            // Si ocurre algún error (conexión, login, etc.), lo mostramos
            e.printStackTrace();
        }
    }
}

