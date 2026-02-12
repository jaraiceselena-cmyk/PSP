package mail;

// Clases necesarias para SMTP
import jakarta.mail.*;
import jakarta.mail.internet.*;

// Para configurar el servidor SMTP
import java.util.Properties;

// Clase que envía correos electrónicos
public class MailService {

    // Método que envía el mensaje recibido por correo
    public static void sendMail(String mensaje) {

        // ===== DATOS DEL CORREO =====

        // Correo que envía el mensaje
        String from = "correo@gmail.com";

        // Correo que recibe el mensaje
        String to = "destino@gmail.com";

        // Contraseña del correo remitente
        String password = "password";

        // ===== CONFIGURACIÓN SMTP =====

        // Creamos objeto Properties
        Properties props = new Properties();

        // Servidor SMTP (ejemplo Gmail)
        props.put("mail.smtp.host", "smtp.gmail.com");

        // Puerto con cifrado TLS
        props.put("mail.smtp.port", "587");

        // Activamos autenticación
        props.put("mail.smtp.auth", "true");

        // Activamos seguridad TLS
        props.put("mail.smtp.starttls.enable", "true");

        // ===== CREACIÓN DE LA SESIÓN =====

        // Creamos la sesión SMTP con autenticación
        Session session = Session.getInstance(
                props,
                new Authenticator() {
                    protected PasswordAuthentication
                    getPasswordAuthentication() {

                        // Enviamos usuario y contraseña
                        return new PasswordAuthentication(from, password);
                    }
                }
        );

        try {
            // ===== CREACIÓN DEL MENSAJE =====

            // Creamos el mensaje usando la sesión
            Message message = new MimeMessage(session);

            // Indicamos el remitente
            message.setFrom(new InternetAddress(from));

            // Indicamos el destinatario
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(to)
            );

            // Asunto del correo
            message.setSubject("Resultado del FTP");

            // Cuerpo del correo (mensaje recibido)
            message.setText(mensaje);

            // ===== ENVÍO DEL CORREO =====

            // Enviamos el correo
            Transport.send(message);

            System.out.println("Correo enviado correctamente.");

        } catch (Exception e) {

            // Si ocurre un error en el envío
            e.printStackTrace();
        }
    }
}
