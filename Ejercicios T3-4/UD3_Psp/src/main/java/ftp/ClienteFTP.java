import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;

import java.io.*;
import java.util.Scanner;

public class ClienteFTP {

    public static void main(String[] args) {
        FTPClient ftp = new FTPClient();
        Scanner sc = new Scanner(System.in);

        try {
            // Pedimos datos de conexión
            System.out.print("Servidor FTP: ");
            String servidor = sc.nextLine();

            System.out.print("Usuario: ");
            String usuario = sc.nextLine();

            System.out.print("Contraseña: ");
            String password = sc.nextLine();

            // Conexión al servidor
            ftp.connect(servidor);
            System.out.println("Conectado al servidor FTP");

            // Login
            if (!ftp.login(usuario, password)) {
                System.out.println("Error de autenticación");
                return;
            }

            System.out.println("Login correcto");
            ftp.enterLocalPassiveMode();
            ftp.setFileType(FTP.BINARY_FILE_TYPE);

            // Mostrar archivos del directorio actual
            System.out.println("\nContenido del directorio:");
            for (String archivo : ftp.listNames()) {
                System.out.println(" - " + archivo);
            }

            // Menú simple
            System.out.println("\n1. Subir archivo");
            System.out.println("2. Descargar archivo");
            System.out.print("Opción: ");
            int opcion = sc.nextInt();
            sc.nextLine(); // limpiar buffer

            if (opcion == 1) {
                // Subir archivo
                System.out.print("Ruta del archivo local: ");
                String rutaLocal = sc.nextLine();

                System.out.print("Nombre en el servidor: ");
                String nombreRemoto = sc.nextLine();

                FileInputStream fis = new FileInputStream(rutaLocal);
                boolean enviado = ftp.storeFile(nombreRemoto, fis);
                fis.close();

                if (enviado) {
                    System.out.println("Archivo subido correctamente");
                } else {
                    System.out.println("Error al subir el archivo");
                }

            } else if (opcion == 2) {
                // Descargar archivo
                System.out.print("Nombre del archivo en el servidor: ");
                String archivoRemoto = sc.nextLine();

                System.out.print("Ruta donde guardarlo: ");
                String rutaLocal = sc.nextLine();

                FileOutputStream fos = new FileOutputStream(rutaLocal);
                boolean descargado = ftp.retrieveFile(archivoRemoto, fos);
                fos.close();

                if (descargado) {
                    System.out.println("Archivo descargado correctamente");
                } else {
                    System.out.println("Error al descargar el archivo");
                }
            }

            // Cerrar sesión
            ftp.logout();
            ftp.disconnect();
            System.out.println("Desconectado del servidor");

        } catch (IOException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}
