// Clase para conectarse a servidores FTP
import org.apache.commons.net.ftp.FTPClient;

// Clases necesarias para enviar correos con SMTP
        import jakarta.mail.*;
        import jakarta.mail.internet.*;

// Para manejar errores de entrada/salida (FTP)
        import java.io.IOException;

// Para configurar el servidor SMTP
        import java.util.Properties;

public class FTP_SMTP_CONTROL_DE_ERRORES {

    public static void main(String[] args) {

        // Variable donde guardaremos el resultado final
        // (mensaje que se enviará por correo)
        String resultado;

        // Creamos el cliente FTP
        FTPClient ftp = new FTPClient();

        try {
            // Intentamos conectarnos al servidor FTP (puerto 21 por defecto)
            ftp.connect("ftp.servidor.com");

            // Iniciamos sesión en el servidor FTP con usuario y contraseña
            ftp.login("usuario", "password");

            // Obtenemos el listado de nombres de archivos del directorio actual
            String[] files = ftp.listNames();

            // Si no hay archivos o el servidor devuelve null
            if (files == null || files.length == 0) {

                // Mensaje indicando que el FTP está vacío
                resultado = "No hay archivos en el FTP.";

            } else {
                // Creamos un StringBuilder para construir el mensaje
                StringBuilder sb = new StringBuilder();

                // Añadimos el número total de archivos
                sb.append("Número de archivos: ")
                        .append(files.length)
                        .append("\n\n");

                // Recorremos todos los archivos
                for (String file : files) {

                    // Añadimos cada nombre de archivo al mensaje
                    sb.append(file).append("\n");
                }

                // Convertimos el StringBuilder a String
                resultado = sb.toString();
            }

            // Cerramos la sesión FTP
            ftp.logout();

            // Cerramos la conexión FTP
            ftp.disconnect();

        } catch (IOException e) {
            // Si ocurre cualquier error al conectar o leer el FTP,
            // guardamos un mensaje de error
            resultado = "Error al conectar al servidor FTP.";
        }

        // Enviamos el resultado (éxito o error) por correo
        enviarCorreo(resultado);
    }

    // Método encargado de enviar un correo SMTP
    private static void enviarCorreo(String mensaje) {

        // Dirección de correo que envía el mensaje
        String from = "correo@gmail.com";

        // Dirección de correo que recibe el mensaje
        String to = "destino@gmail.com";

        // Contraseña del correo origen
        String password = "password";

        // Propiedades para configurar el servidor SMTP
        Properties props = new Properties();

        // Servidor SMTP (Gmail)
        props.put("mail.smtp.host", "smtp.gmail.com");

        // Puerto SMTP (587 = STARTTLS)
        props.put("mail.smtp.port", "587");

        // Indicamos que el servidor requiere autenticación
        props.put("mail.smtp.auth", "true");

        // Activamos el cifrado TLS
        props.put("mail.smtp.starttls.enable", "true");

        // Creamos la sesión SMTP con autenticación
        Session session = Session.getInstance(
                props,

                // Authenticator envía usuario y contraseña al servidor SMTP
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(from, password);
                    }
                }
        );

        try {
            // Creamos el mensaje de correo usando la sesión SMTP
            Message message = new MimeMessage(session);

            // Indicamos el remitente del correo
            message.setFrom(new InternetAddress(from));

            // Indicamos el destinatario del correo
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(to)
            );

            // Asunto del correo
            message.setSubject("Estado del FTP");

            // Cuerpo del correo (mensaje generado en la parte FTP)
            message.setText(mensaje);

            // Enviamos el correo
            Transport.send(message);

            // Confirmación por consola
            System.out.println("Correo enviado");

        } catch (Exception e) {
            // Mostramos cualquier error relacionado con el envío del correo
            e.printStackTrace();
        }
    }
}
