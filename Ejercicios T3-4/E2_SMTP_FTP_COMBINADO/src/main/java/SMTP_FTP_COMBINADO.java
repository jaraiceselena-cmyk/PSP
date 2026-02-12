// Clase FTPClient: permite conectarse a un servidor FTP
import org.apache.commons.net.ftp.FTPClient;

// Clases necesarias para enviar correos con SMTP
import jakarta.mail.*;
import jakarta.mail.internet.*;

// Para manejar excepciones de entrada/salida
import java.io.IOException;

// Para configurar el servidor SMTP
import java.util.Properties;

public class SMTP_FTP_COMBINADO {

    public static void main(String[] args) {

        // StringBuilder para ir guardando el listado de archivos del FTP
        StringBuilder listado = new StringBuilder();

        /* ======================
           PARTE FTP
           ====================== */

        // Creamos el cliente FTP
        FTPClient ftp = new FTPClient();

        try {
            // Nos conectamos al servidor FTP (puerto 21 por defecto)
            ftp.connect("ftp.servidor.com");

            // Iniciamos sesión en el servidor FTP con usuario y contraseña
            ftp.login("usuario", "password");

            // Obtenemos los nombres de los archivos del directorio actual
            String[] files = ftp.listNames();

            // Recorremos la lista de archivos
            for (String file : files) {

                // Añadimos cada nombre al StringBuilder
                listado.append(file).append("\n");
            }

            // Cerramos la sesión FTP
            ftp.logout();

            // Cerramos la conexión FTP
            ftp.disconnect();

        } catch (IOException e) {
            // Si falla la conexión FTP, mostramos el error y salimos
            e.printStackTrace();
            return;
        }

        /* ======================
           PARTE SMTP
           ====================== */

        // Dirección de correo que envía el mensaje
        String from = "correo@gmail.com";

        // Dirección de correo que recibe el mensaje
        String to = "destino@gmail.com";

        // Contraseña del correo origen
        String password = "password";

        // Configuración del servidor SMTP
        Properties props = new Properties();

        // Servidor SMTP (Gmail)
        props.put("mail.smtp.host", "smtp.gmail.com");

        // Puerto SMTP (587 = STARTTLS)
        props.put("mail.smtp.port", "587");

        // Indicamos que el servidor requiere autenticación
        props.put("mail.smtp.auth", "true");

        // Activamos cifrado TLS
        props.put("mail.smtp.starttls.enable", "true");

        // Creamos una sesión SMTP con autenticación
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
            message.setSubject("Listado FTP");

            // Cuerpo del mensaje: listado de archivos obtenidos del FTP
            message.setText(listado.toString());

            // Enviamos el correo
            Transport.send(message);

            // Confirmación por consola
            System.out.println("Correo enviado correctamente");

        } catch (Exception e) {
            // Mostramos cualquier error relacionado con el envío del correo
            e.printStackTrace();
        }
    }
}
