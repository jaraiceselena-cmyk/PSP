import ftp.FtpService;
import mail.MailService;

// Clase principal del ejercicio 2
public class Ejercicio2 {

    public static void main(String[] args) {

        // ===== PARTE FTP =====

        // Obtenemos el resultado del FTP
        String resultado = FtpService.getListado();

        // Mostramos el resultado por consola
        System.out.println("Resultado obtenido del FTP:");
        System.out.println(resultado);

        // ===== PARTE SMTP =====

        // Enviamos el resultado por correo
        MailService.sendMail(resultado);
    }
}
