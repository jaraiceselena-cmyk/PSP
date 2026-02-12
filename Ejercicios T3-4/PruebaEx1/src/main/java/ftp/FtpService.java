package ftp;

// Importamos el cliente FTP
import org.apache.commons.net.ftp.FTPClient;

// Para manejar errores de entrada/salida
import java.io.IOException;

// Clase que gestiona el acceso FTP
public class FtpService {

    // Obtiene el listado de archivos del servidor FTP
    public static String getListado() {

        // Creamos el cliente FTP
        FTPClient ftp = new FTPClient();

        // StringBuilder para construir el resultado
        StringBuilder resultado = new StringBuilder();

        try {
            // Nos conectamos al servidor FTP
            ftp.connect("ftp.servidor.com");

            // Iniciamos sesión
            ftp.login("usuario", "password");

            // Obtenemos los nombres de los archivos
            String[] files = ftp.listNames();

            // Si no hay archivos
            if (files == null || files.length == 0) {

                resultado.append("No hay archivos en el FTP");

            } else {

                // Indicamos el número de archivos
                resultado.append("Archivos (")
                        .append(files.length)
                        .append("):\n");

                // Recorremos el listado
                for (String file : files) {
                    resultado.append(file).append("\n");
                }
            }

            // Cerramos sesión y conexión
            ftp.logout();
            ftp.disconnect();

        } catch (IOException e) {
            // Si falla la conexión FTP
            return "Error al conectar con el FTP";
        }

        // Devolvemos el resultado
        return resultado.toString();
    }
}
/*package ftp;

// Cliente FTP de Apache
        import org.apache.commons.net.ftp.FTPClient;

// Para manejar errores de conexión
        import java.io.IOException;

// Clase que gestiona el acceso al servidor FTP
public class FtpService {

    // Método que obtiene el listado de archivos
    public static String getListado() {

        // Creamos el cliente FTP
        FTPClient ftp = new FTPClient();

        // Usamos StringBuilder para construir el mensaje final
        StringBuilder resultado = new StringBuilder();

        try {
            // Nos conectamos al servidor FTP (puerto 21 por defecto)
            ftp.connect("ftp.servidor.com");

            // Iniciamos sesión con usuario y contraseña
            ftp.login("usuario", "password");

            // Obtenemos el listado de nombres de archivos
            String[] files = ftp.listNames();

            // Si el servidor no devuelve archivos
            if (files == null || files.length == 0) {

                resultado.append("No hay archivos en el FTP.");

            } else {

                // Indicamos cuántos archivos hay
                resultado.append("Número de archivos: ")
                        .append(files.length)
                        .append("\n\n");

                // Recorremos el array de archivos
                for (String file : files) {
                    resultado.append(file).append("\n");
                }
            }

            // Cerramos sesión FTP
            ftp.logout();

            // Cerramos conexión FTP
            ftp.disconnect();

        } catch (IOException e) {

            // Si ocurre un error de conexión
            return "Error al conectar con el servidor FTP.";
        }

        // Devolvemos el mensaje construido
        return resultado.toString();
    }
}
 */

