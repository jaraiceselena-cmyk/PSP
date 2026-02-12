import java.util.UUID;

public class TokenEjemplo {

    public static void main(String[] args) {

        // Generamos un token único
        String token = UUID.randomUUID().toString();

        System.out.println("Token generado: " + token);
    }
}
