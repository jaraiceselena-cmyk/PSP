//Permita registrar un usuario usando hash + salt
//
//Permita hacer login verificando la contraseña
//
//Si el login es correcto:
//
//Realice una petición HTTP GET a una API
//
//Muestre el código HTTP y la respuesta
//
//Si el login falla:
//
//No se realiza la petición HTTP



    // Importamos las utilidades de seguridad
import util.PasswordUtil;

// Importamos el cliente HTTP
import http.ApiClient;

    public class MainApp {

        public static void main(String[] args) throws Exception {

            // ================= REGISTRO =================

            // Contraseña original del usuario
            String password = "1234";

            // Generamos un salt aleatorio
            String salt = PasswordUtil.generateSalt();

            // Generamos el hash de la contraseña
            String hash = PasswordUtil.hashPassword(password, salt);

            // ================= LOGIN =================

            // Verificamos la contraseña introducida
            boolean loginOK =
                    PasswordUtil.verifyPassword("1234", salt, hash);

            // Si el login es correcto
            if (loginOK) {

                System.out.println("Login correcto");

                // Llamamos a la API HTTP
                ApiClient.callApi();

            } else {

                // Si el login falla
                System.out.println("Login incorrecto");
            }
        }

}
