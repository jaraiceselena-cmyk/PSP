
public class AutenticacionCompletaIntentosLimitados {

    private static final String SALT = "abc123";
    private static final String HASH_PASSWORD =
            PasswordUtil.hashPassword("1234", SALT);

    private static int intentos = 0;
    private static final int MAX_INTENTOS = 3;

    public static void main(String[] args) {

        login("1234");   // correcto
        login("1111");   // fallo
        login("2222");   // fallo
        login("3333");   // bloqueo
    }

    public static void login(String passwordIntroducida) {

        // Si se superan los intentos, bloqueamos
        if (intentos >= MAX_INTENTOS) {
            System.out.println("Usuario bloqueado");
            return;
        }

        // Verificamos la contraseña
        boolean ok = PasswordUtil.verifyPassword(
                passwordIntroducida, SALT, HASH_PASSWORD
        );

        if (ok) {
            System.out.println("Login correcto");
            intentos = 0; // reiniciamos intentos
        } else {
            intentos++;
            System.out.println("Login incorrecto. Intentos: " + intentos);
        }
    }
}
