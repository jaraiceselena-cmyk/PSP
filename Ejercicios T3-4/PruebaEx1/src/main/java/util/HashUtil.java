package util;

// Importamos clases para trabajar con texto
import java.nio.charset.StandardCharsets;

// Importamos la clase para generar hashes
import java.security.MessageDigest;

// Para codificar el hash en Base64
import java.util.Base64;

// Clase utilitaria para trabajar con hashes
public class HashUtil {

    // Método que genera un hash SHA-256 a partir de un texto
    public static String getHash(String texto) {
        try {
            // Creamos el algoritmo SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Convertimos el texto a bytes y calculamos el hash
            byte[] hashBytes = digest.digest(
                    texto.getBytes(StandardCharsets.UTF_8)
            );

            // Convertimos el hash a Base64 para poder guardarlo
            return Base64.getEncoder().encodeToString(hashBytes);

        } catch (Exception e) {
            // Si ocurre algún error, lanzamos una excepción
            throw new RuntimeException(e);
        }
    }
}
