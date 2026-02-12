import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class HashUtil {

    // Genera el hash SHA-256 de un texto
    public static String getHash(String msg) {
        try {
            // Convertimos el mensaje a bytes (UTF-16)
            byte[] msgBytes = msg.getBytes(StandardCharsets.UTF_16LE);

            // Creamos el algoritmo SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Calculamos el hash
            byte[] hashValue = digest.digest(msgBytes);

            // Convertimos el hash a Base64 para guardarlo o mostrarlo
            return Base64.getEncoder().encodeToString(hashValue);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // Comprueba si un mensaje coincide con un hash
    public static boolean checkHash(String msg, String hash) {
        try {
            // Convertimos el mensaje original a bytes
            byte[] msgBytes = msg.getBytes(StandardCharsets.UTF_16LE);

            // Decodificamos el hash almacenado
            byte[] hashBytes = Base64.getDecoder().decode(hash);

            // Calculamos el hash del mensaje recibido
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashValue = digest.digest(msgBytes);

            // Comparamos byte a byte
            for (int i = 0; i < hashBytes.length; i++) {
                if (hashValue[i] != hashBytes[i]) {
                    return false;
                }
            }
            return true;

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // Programa de prueba (demostración completa)
    public static void main(String[] args) {

        String mensajeOriginal = "Hola Mundo";

        // Generamos el hash del mensaje
        String hashGuardado = getHash(mensajeOriginal);

        System.out.println("Mensaje original: " + mensajeOriginal);
        System.out.println("Hash almacenado: " + hashGuardado);

        // Comprobamos el hash (caso correcto)
        boolean correcto = checkHash("Hola Mundo", hashGuardado);
        System.out.println("¿Hash correcto? " + correcto);

        // Comprobamos el hash (caso incorrecto)
        boolean incorrecto = checkHash("Hola mundo", hashGuardado);
        System.out.println("¿Hash correcto tras cambiar el mensaje? " + incorrecto);
    }
}
