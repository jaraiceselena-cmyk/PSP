import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {

    // Genera un salt aleatorio
    public static String generateSalt() {
        // SecureRandom es criptográficamente seguro
        SecureRandom random = new SecureRandom();

        byte[] salt = new byte[16];
        random.nextBytes(salt);

        // Convertimos el salt a Base64 para guardarlo
        return Base64.getEncoder().encodeToString(salt);
    }

    // Genera el hash de la contraseña + salt
    public static String hashPassword(String password, String salt) {
        try {
            // Unimos contraseña y salt
            String passwordSalt = password + salt;

            byte[] bytes = passwordSalt.getBytes(StandardCharsets.UTF_8);

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(bytes);

            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // Comprueba si la contraseña introducida es correcta
    public static boolean verifyPassword(String passwordInput,
                                         String storedSalt,
                                         String storedHash) {

        // Calculamos el hash con la contraseña introducida y el salt guardado
        String newHash = hashPassword(passwordInput, storedSalt);

        // Comparamos hashes
        return newHash.equals(storedHash);
    }

    // PROGRAMA DE PRUEBA (LOGIN COMPLETO)
    public static void main(String[] args) {

        // ===== REGISTRO DE USUARIO =====
        String password = "1234";

        String salt = generateSalt();
        String hash = hashPassword(password, salt);

        System.out.println("Salt guardado: " + salt);
        System.out.println("Hash guardado: " + hash);

        // ===== LOGIN CORRECTO =====
        boolean loginOK = verifyPassword("1234", salt, hash);
        System.out.println("Login correcto: " + loginOK);

        // ===== LOGIN INCORRECTO =====
        boolean loginFail = verifyPassword("12345", salt, hash);
        System.out.println("Login incorrecto: " + loginFail);
    }
}
