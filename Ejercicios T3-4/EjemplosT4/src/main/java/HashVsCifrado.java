public class HashVsCifrado {

    public static void main(String[] args) {

        String password = "1234";

        // HASH (no reversible)
        String hash = HashUtil.getHash(password);

        // CIFRADO (reversible) -> NO usar para contraseñas
        String cifrado = cifrar(password);

        System.out.println("Hash: " + hash);
        System.out.println("Cifrado: " + cifrado);
    }

    // Ejemplo FICTICIO de cifrado
    public static String cifrar(String texto) {
        return new StringBuilder(texto).reverse().toString();
    }
}
