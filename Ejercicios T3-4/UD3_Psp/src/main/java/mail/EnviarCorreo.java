package mail;

import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.util.Properties;
import java.util.Scanner;

public class EnviarCorreo {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Datos del usuario
        System.out.print("Correo emisor: ");
        String emisor = sc.nextLine();

        System.out.print("Contraseña: ");
        String password = sc.nextLine();

        System.out.print("Correo destinatario: ");
        String destinatario = sc.nextLine();

        System.out.print("Asunto: ");
        String asunto = sc.nextLine();

        System.out.print("Mensaje: ");
        String mensajeTexto = sc.nextLine();

        // Configuración SMTP (ejemplo Gmail)
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // Sesión
        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(emisor, password);
            }
        });

        try {
            // Crear mensaje
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(emisor));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
            message.setSubject(asunto);
            message.setText(mensajeTexto);

            // Enviar correo
            Transport.send(message);

            System.out.println("Correo enviado correctamente");

        } catch (MessagingException e) {
            System.out.println("Error al enviar el correo: " + e.getMessage());
        }
    }
}
