import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class HashUtil {

    // Genera el hash SHA-256 de un texto
    public static String getHash(String texto) {
        try {
            // Convertimos el texto a bytes
            byte[] textoBytes = texto.getBytes(StandardCharsets.UTF_8);

            // Creamos el algoritmo SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Calculamos el hash
            byte[] hashBytes = digest.digest(textoBytes);

            // Convertimos el hash a Base64 para poder guardarlo o mostrarlo
            return Base64.getEncoder().encodeToString(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al generar el hash", e);
        }
    }

    // Comprueba si un texto coincide con un hash dado
    public static boolean checkHash(String texto, String hashGuardado) {
        // Generamos el hash del texto recibido
        String nuevoHash = getHash(texto);

        // Comparamos ambos hashes
        return nuevoHash.equals(hashGuardado);
    }

    // Programa de prueba
    public static void main(String[] args) {

        String mensaje = "Hola Mundo";

        // Generamos el hash
        String hash = getHash(mensaje);

        System.out.println("Mensaje: " + mensaje);
        System.out.println("Hash: " + hash);

        // Comprobación correcta
        System.out.println("¿Hash correcto? " +
                checkHash("Hola Mundo", hash));

        // Comprobación incorrecta
        System.out.println("¿Hash correcto tras cambiar el texto? " +
                checkHash("Hola mundo", hash));
    }
}
