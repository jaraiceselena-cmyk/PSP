// Importamos todas las clases necesarias para trabajar con correo (SMTP)
import jakarta.mail.*;

// Importamos clases específicas para crear mensajes de correo (direcciones, MIME, etc.)
        import jakarta.mail.internet.*;

// Importamos Properties para configurar el servidor SMTP
        import java.util.Properties;

public class MailExample {

    public static void main(String[] args) {

        // Dirección de correo que ENVÍA el mensaje
        String from = "correo@gmail.com";

        // Dirección de correo que RECIBE el mensaje
        String to = "destino@gmail.com";

        // Contraseña de la cuenta de correo origen
        String password = "password";

        // Creamos un objeto Properties para configurar el servidor SMTP
        Properties props = new Properties();

        // Servidor SMTP que vamos a utilizar (Gmail en este caso)
        props.put("mail.smtp.host", "smtp.gmail.com");

        // Puerto SMTP (587 = STARTTLS)
        props.put("mail.smtp.port", "587");

        // Indicamos que el servidor requiere autenticación
        props.put("mail.smtp.auth", "true");

        // Activamos el cifrado TLS (seguridad)
        props.put("mail.smtp.starttls.enable", "true");

        // Creamos la sesión SMTP con autenticación
        Session session = Session.getInstance(props,

                // Authenticator se encarga de enviar usuario y contraseña al servidor
                new Authenticator() {

                    // Método que devuelve las credenciales de la cuenta
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(from, password);
                    }
                });

        try {
            // Creamos el mensaje de correo usando la sesión SMTP
            Message message = new MimeMessage(session);

            // Indicamos quién envía el correo
            message.setFrom(new InternetAddress(from));

            // Indicamos el destinatario del correo
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(to));

            // Asunto del correo
            message.setSubject("Prueba");

            // Cuerpo del mensaje (texto plano)
            message.setText("Hola desde Java");

            // Enviamos el correo al servidor SMTP
            Transport.send(message);

            // Mensaje de confirmación por consola
            System.out.println("Correo enviado");

        } catch (Exception e) {
            // Si ocurre algún error, lo mostramos por consola
            e.printStackTrace();
        }
    }
}