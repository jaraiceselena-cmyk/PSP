package util;

// Para generar valores aleatorios seguros
import java.security.SecureRandom;

// Para codificar en Base64
import java.util.Base64;

// Clase para gestionar contraseñas de forma segura
public class PasswordUtil {

    // Genera un salt aleatorio
    public static String generateSalt() {

        // Creamos un array de 16 bytes
        byte[] salt = new byte[16];

        // SecureRandom es criptográficamente seguro
        SecureRandom random = new SecureRandom();

        // Rellenamos el array con valores aleatorios
        random.nextBytes(salt);

        // Convertimos el salt a Base64 para guardarlo
        return Base64.getEncoder().encodeToString(salt);
    }

    // Genera el hash de una contraseña usando el salt
    public static String hashPassword(String password, String salt) {

        // Concatenamos la contraseña con el salt
        String passwordSalt = password + salt;

        // Generamos el hash
        return HashUtil.getHash(passwordSalt);
    }

    // Verifica si la contraseña introducida es correcta
    public static boolean verifyPassword(String inputPassword,
                                         String storedSalt,
                                         String storedHash) {

        // Calculamos el hash con la contraseña introducida
        String newHash = hashPassword(inputPassword, storedSalt);

        // Comparamos el hash calculado con el almacenado
        return newHash.equals(storedHash);
    }
}
