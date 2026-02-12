public class AutorizacionEjemplo {

    public static void main(String[] args) {

        String rol = "USER";

        if (rol.equals("ADMIN")) {
            System.out.println("Acceso total");
        } else {
            System.out.println("Acceso limitado");
        }
    }
}
