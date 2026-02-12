import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;

/**
 * EJERCICIO: Cifrado Híbrido (Simétrico + Asimétrico)
 * 
 * Este ejercicio demuestra cómo:
 * - Combinar cifrado simétrico (AES) y asimétrico (RSA)
 * - Implementar el esquema usado en TLS/SSL
 * - Intercambiar claves de forma segura
 * - Cifrar archivos grandes eficientemente
 * 
 * FUNCIONAMIENTO:
 * 1. Se genera una clave AES aleatoria (simétrica)
 * 2. Los datos se cifran con AES (rápido)
 * 3. La clave AES se cifra con RSA pública (seguro)
 * 4. Se envía: [Clave AES cifrada] + [Datos cifrados con AES]
 * 5. Receptor: descifra clave AES con RSA privada
 * 6. Usa la clave AES para descifrar los datos
 * 
 * VENTAJAS:
 * - Seguridad de RSA (intercambio de clave)
 * - Velocidad de AES (cifrado de datos)
 * - No hay límite de tamaño de datos (como en RSA puro)
 * 
 * CASOS DE USO:
 * - HTTPS/TLS
 * - Email cifrado (S/MIME, PGP)
 * - VPN
 * - Cifrado de archivos grandes
 */
public class Ejercicio_CifradoHibrido {
    
    // ==================== CLASES DE MODELO ====================
    
    /**
     * Representa un par de claves RSA
     */
    static class RSAKeyPair {
        String privateKey;
        String publicKey;
        
        public RSAKeyPair(String privateKey, String publicKey) {
            this.privateKey = privateKey;
            this.publicKey = publicKey;
        }
    }
    
    /**
     * Paquete de datos cifrados híbrido
     */
    static class HybridEncryptedPackage {
        byte[] encryptedAESKey;  // Clave AES cifrada con RSA
        byte[] encryptedData;    // Datos cifrados con AES
        byte[] iv;               // IV usado en AES
        
        public HybridEncryptedPackage(byte[] encryptedAESKey, byte[] encryptedData, byte[] iv) {
            this.encryptedAESKey = encryptedAESKey;
            this.encryptedData = encryptedData;
            this.iv = iv;
        }
        
        /**
         * Guarda el paquete en archivo
         */
        public void saveToFile(String filename) throws IOException {
            try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(filename))) {
                // Escribir longitudes y datos
                dos.writeInt(encryptedAESKey.length);
                dos.write(encryptedAESKey);
                
                dos.writeInt(iv.length);
                dos.write(iv);
                
                dos.writeInt(encryptedData.length);
                dos.write(encryptedData);
            }
        }
        
        /**
         * Carga el paquete desde archivo
         */
        public static HybridEncryptedPackage loadFromFile(String filename) throws IOException {
            try (DataInputStream dis = new DataInputStream(new FileInputStream(filename))) {
                // Leer clave AES cifrada
                int keyLen = dis.readInt();
                byte[] encryptedAESKey = new byte[keyLen];
                dis.readFully(encryptedAESKey);
                
                // Leer IV
                int ivLen = dis.readInt();
                byte[] iv = new byte[ivLen];
                dis.readFully(iv);
                
                // Leer datos cifrados
                int dataLen = dis.readInt();
                byte[] encryptedData = new byte[dataLen];
                dis.readFully(encryptedData);
                
                return new HybridEncryptedPackage(encryptedAESKey, encryptedData, iv);
            }
        }
    }
    
    // ==================== GENERACIÓN DE CLAVES ====================
    
    /**
     * Genera un par de claves RSA
     */
    static RSAKeyPair generateRSAKeyPair(int keySize) {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(keySize);
            KeyPair pair = keyGen.generateKeyPair();
            
            String privateKey = Base64.getEncoder().encodeToString(
                pair.getPrivate().getEncoded()
            );
            String publicKey = Base64.getEncoder().encodeToString(
                pair.getPublic().getEncoded()
            );
            
            return new RSAKeyPair(privateKey, publicKey);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generando claves RSA", e);
        }
    }
    
    /**
     * Genera una clave AES aleatoria
     */
    static SecretKey generateAESKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256); // AES-256
            return keyGen.generateKey();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generando clave AES", e);
        }
    }
    
    /**
     * Genera un IV aleatorio para AES
     */
    static byte[] generateIV() {
        byte[] iv = new byte[16]; // 16 bytes para AES
        new SecureRandom().nextBytes(iv);
        return iv;
    }
    
    // ==================== CIFRADO HÍBRIDO ====================
    
    /**
     * Cifra datos usando cifrado híbrido
     * 
     * PROCESO:
     * 1. Genera clave AES aleatoria
     * 2. Cifra los datos con AES
     * 3. Cifra la clave AES con RSA pública
     * 4. Retorna paquete con todo
     */
    static HybridEncryptedPackage hybridEncrypt(String plainText, String recipientPublicKey) {
        try {
            // 1. Generar clave AES aleatoria
            SecretKey aesKey = generateAESKey();
            byte[] iv = generateIV();
            
            // 2. Cifrar datos con AES
            Cipher aesCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec secretKeySpec = new SecretKeySpec(aesKey.getEncoded(), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            
            aesCipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivSpec);
            byte[] encryptedData = aesCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            
            // 3. Cifrar clave AES con RSA pública
            byte[] publicKeyBytes = Base64.getDecoder().decode(recipientPublicKey);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(publicKeyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PublicKey publicKey = kf.generatePublic(spec);
            
            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            rsaCipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encryptedAESKey = rsaCipher.doFinal(aesKey.getEncoded());
            
            // 4. Crear y retornar paquete
            return new HybridEncryptedPackage(encryptedAESKey, encryptedData, iv);
            
        } catch (Exception e) {
            throw new RuntimeException("Error en cifrado híbrido", e);
        }
    }
    
    /**
     * Descifra datos usando cifrado híbrido
     * 
     * PROCESO:
     * 1. Descifra clave AES con RSA privada
     * 2. Descifra datos con la clave AES
     * 3. Retorna texto plano
     */
    static String hybridDecrypt(HybridEncryptedPackage pkg, String recipientPrivateKey) {
        try {
            // 1. Descifrar clave AES con RSA privada
            byte[] privateKeyBytes = Base64.getDecoder().decode(recipientPrivateKey);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(privateKeyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PrivateKey privateKey = kf.generatePrivate(spec);
            
            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            rsaCipher.init(Cipher.DECRYPT_MODE, privateKey);
            byte[] aesKeyBytes = rsaCipher.doFinal(pkg.encryptedAESKey);
            
            // 2. Descifrar datos con clave AES
            SecretKeySpec secretKeySpec = new SecretKeySpec(aesKeyBytes, "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(pkg.iv);
            
            Cipher aesCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            aesCipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);
            byte[] decryptedData = aesCipher.doFinal(pkg.encryptedData);
            
            return new String(decryptedData, StandardCharsets.UTF_8);
            
        } catch (Exception e) {
            throw new RuntimeException("Error en descifrado híbrido", e);
        }
    }
    
    // ==================== CIFRADO DE ARCHIVOS ====================
    
    /**
     * Cifra un archivo usando cifrado híbrido
     */
    static void hybridEncryptFile(String inputFile, String outputFile, String recipientPublicKey) {
        try {
            // Leer archivo
            byte[] fileData = new FileInputStream(inputFile).readAllBytes();
            String content = new String(fileData, StandardCharsets.UTF_8);
            
            // Cifrar
            HybridEncryptedPackage pkg = hybridEncrypt(content, recipientPublicKey);
            
            // Guardar
            pkg.saveToFile(outputFile);
            
        } catch (Exception e) {
            throw new RuntimeException("Error cifrando archivo", e);
        }
    }
    
    /**
     * Descifra un archivo usando cifrado híbrido
     */
    static void hybridDecryptFile(String inputFile, String outputFile, String recipientPrivateKey) {
        try {
            // Cargar paquete cifrado
            HybridEncryptedPackage pkg = HybridEncryptedPackage.loadFromFile(inputFile);
            
            // Descifrar
            String content = hybridDecrypt(pkg, recipientPrivateKey);
            
            // Guardar
            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                fos.write(content.getBytes(StandardCharsets.UTF_8));
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Error descifrando archivo", e);
        }
    }
    
    // ==================== EJEMPLOS Y DEMOSTRACIONES ====================
    
    /**
     * Ejemplo básico de cifrado híbrido
     */
    static void ejemploBasico() {
        System.out.println("\n=== EJEMPLO BÁSICO: Cifrado Híbrido ===\n");
        
        // 1. Generar claves RSA del receptor
        System.out.println("1. Generando claves RSA del receptor...");
        RSAKeyPair bobKeys = generateRSAKeyPair(2048);
        System.out.println("   ✓ Claves generadas (2048 bits)");
        
        // 2. Mensaje a cifrar
        String mensaje = "Este es un mensaje confidencial que será cifrado usando " +
                        "el esquema híbrido AES+RSA, combinando la seguridad de RSA " +
                        "con la velocidad de AES. Este mensaje puede ser muy largo " +
                        "sin problemas de tamaño.";
        
        System.out.println("\n2. Mensaje original:");
        System.out.println("   " + mensaje);
        System.out.println("   Longitud: " + mensaje.length() + " caracteres");
        
        // 3. Cifrar
        System.out.println("\n3. Cifrando con esquema híbrido...");
        long startEncrypt = System.currentTimeMillis();
        HybridEncryptedPackage pkg = hybridEncrypt(mensaje, bobKeys.publicKey);
        long encryptTime = System.currentTimeMillis() - startEncrypt;
        
        System.out.println("   ✓ Cifrado completado en " + encryptTime + " ms");
        System.out.println("   - Clave AES cifrada: " + pkg.encryptedAESKey.length + " bytes");
        System.out.println("   - IV: " + pkg.iv.length + " bytes");
        System.out.println("   - Datos cifrados: " + pkg.encryptedData.length + " bytes");
        System.out.println("   - Total: " + 
            (pkg.encryptedAESKey.length + pkg.iv.length + pkg.encryptedData.length) + " bytes");
        
        // 4. Descifrar
        System.out.println("\n4. Descifrando con clave privada...");
        long startDecrypt = System.currentTimeMillis();
        String descifrado = hybridDecrypt(pkg, bobKeys.privateKey);
        long decryptTime = System.currentTimeMillis() - startDecrypt;
        
        System.out.println("   ✓ Descifrado completado en " + decryptTime + " ms");
        
        // 5. Verificar
        System.out.println("\n5. Verificación:");
        if (mensaje.equals(descifrado)) {
            System.out.println("   ✓ El mensaje descifrado coincide con el original");
        } else {
            System.out.println("   ✗ ERROR: Los mensajes no coinciden");
        }
    }
    
    /**
     * Demostración de comunicación segura entre Alice y Bob
     */
    static void demoComunicacionSegura() {
        System.out.println("\n=== DEMOSTRACIÓN: Comunicación Segura ===\n");
        
        System.out.println("Escenario: Alice y Bob quieren comunicarse de forma segura\n");
        
        // 1. Generar claves para ambos
        System.out.println("1. Generando claves para Alice y Bob...");
        RSAKeyPair aliceKeys = generateRSAKeyPair(2048);
        RSAKeyPair bobKeys = generateRSAKeyPair(2048);
        System.out.println("   ✓ Alice tiene su par de claves");
        System.out.println("   ✓ Bob tiene su par de claves");
        
        // 2. Alice envía mensaje a Bob
        System.out.println("\n2. Alice envía un mensaje a Bob:");
        String mensajeAlice = "Hola Bob, la reunión es mañana a las 10:00 en la sala B";
        System.out.println("   Mensaje: \"" + mensajeAlice + "\"");
        
        System.out.println("\n   Alice cifra con la clave PÚBLICA de Bob...");
        HybridEncryptedPackage pkgParaBob = hybridEncrypt(mensajeAlice, bobKeys.publicKey);
        System.out.println("   ✓ Mensaje cifrado y listo para enviar");
        
        // 3. Bob recibe y descifra
        System.out.println("\n3. Bob recibe el mensaje cifrado:");
        System.out.println("   Bob descifra con su clave PRIVADA...");
        String mensajeRecibido = hybridDecrypt(pkgParaBob, bobKeys.privateKey);
        System.out.println("   Mensaje descifrado: \"" + mensajeRecibido + "\"");
        
        // 4. Bob responde a Alice
        System.out.println("\n4. Bob responde a Alice:");
        String mensajeBob = "Perfecto Alice, allí estaré. Gracias por confirmar.";
        System.out.println("   Mensaje: \"" + mensajeBob + "\"");
        
        System.out.println("\n   Bob cifra con la clave PÚBLICA de Alice...");
        HybridEncryptedPackage pkgParaAlice = hybridEncrypt(mensajeBob, aliceKeys.publicKey);
        System.out.println("   ✓ Mensaje cifrado");
        
        // 5. Alice recibe y descifra
        System.out.println("\n5. Alice recibe la respuesta:");
        System.out.println("   Alice descifra con su clave PRIVADA...");
        String respuestaRecibida = hybridDecrypt(pkgParaAlice, aliceKeys.privateKey);
        System.out.println("   Mensaje descifrado: \"" + respuestaRecibida + "\"");
        
        System.out.println("\n✓ Comunicación bidireccional segura establecida");
        System.out.println("  Ningún tercero puede leer los mensajes interceptados");
    }
    
    /**
     * Ejemplo de cifrado de archivos
     */
    static void ejemploCifradoArchivos() {
        System.out.println("\n=== EJEMPLO: Cifrado de Archivos ===\n");
        
        String archivoOriginal = "documento_secreto.txt";
        String archivoCifrado = "documento_secreto.enc";
        String archivoDescifrado = "documento_recuperado.txt";
        
        try {
            // 1. Crear archivo de prueba
            System.out.println("1. Creando archivo de prueba...");
            String contenido = "DOCUMENTO CONFIDENCIAL\n" +
                             "======================\n\n" +
                             "Este documento contiene información clasificada.\n" +
                             "Solo personal autorizado puede acceder a este contenido.\n\n" +
                             "Detalles del proyecto secreto:\n" +
                             "- Código de acceso: XYZ-789\n" +
                             "- Ubicación: Sala 42\n" +
                             "- Presupuesto: $1,000,000\n\n" +
                             "Este archivo será cifrado usando el esquema híbrido AES+RSA.";
            
            try (FileOutputStream fos = new FileOutputStream(archivoOriginal)) {
                fos.write(contenido.getBytes(StandardCharsets.UTF_8));
            }
            System.out.println("   ✓ Archivo creado: " + archivoOriginal);
            System.out.println("   Tamaño: " + contenido.length() + " bytes");
            
            // 2. Generar claves
            System.out.println("\n2. Generando claves RSA...");
            RSAKeyPair keys = generateRSAKeyPair(2048);
            System.out.println("   ✓ Claves generadas");
            
            // 3. Cifrar archivo
            System.out.println("\n3. Cifrando archivo...");
            long startEnc = System.currentTimeMillis();
            hybridEncryptFile(archivoOriginal, archivoCifrado, keys.publicKey);
            long encTime = System.currentTimeMillis() - startEnc;
            
            File encFile = new File(archivoCifrado);
            System.out.println("   ✓ Archivo cifrado: " + archivoCifrado);
            System.out.println("   Tamaño cifrado: " + encFile.length() + " bytes");
            System.out.println("   Tiempo: " + encTime + " ms");
            
            // 4. Descifrar archivo
            System.out.println("\n4. Descifrando archivo...");
            long startDec = System.currentTimeMillis();
            hybridDecryptFile(archivoCifrado, archivoDescifrado, keys.privateKey);
            long decTime = System.currentTimeMillis() - startDec;
            
            System.out.println("   ✓ Archivo descifrado: " + archivoDescifrado);
            System.out.println("   Tiempo: " + decTime + " ms");
            
            // 5. Verificar contenido
            System.out.println("\n5. Verificando integridad...");
            String contenidoDescifrado = new String(
                new FileInputStream(archivoDescifrado).readAllBytes(),
                StandardCharsets.UTF_8
            );
            
            if (contenido.equals(contenidoDescifrado)) {
                System.out.println("   ✓ El archivo descifrado es idéntico al original");
            } else {
                System.out.println("   ✗ ERROR: Los archivos no coinciden");
            }
            
            System.out.println("\n✓ Proceso completado exitosamente");
            System.out.println("\nArchivos generados:");
            System.out.println("  - " + archivoOriginal + " (original)");
            System.out.println("  - " + archivoCifrado + " (cifrado)");
            System.out.println("  - " + archivoDescifrado + " (recuperado)");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Comparación: Híbrido vs RSA puro vs AES puro
     */
    static void comparacionAlgoritmos() {
        System.out.println("\n=== COMPARACIÓN DE ALGORITMOS ===\n");
        
        String mensaje = "Este es un mensaje de prueba " + "x".repeat(500);
        
        System.out.println("Mensaje de prueba: " + mensaje.length() + " caracteres\n");
        
        // 1. Generar claves
        RSAKeyPair rsaKeys = generateRSAKeyPair(2048);
        SecretKey aesKey = generateAESKey();
        byte[] iv = generateIV();
        
        System.out.println("┌─────────────────┬──────────────┬─────────────┬──────────────┐");
        System.out.println("│ ALGORITMO       │ TIEMPO (ms)  │ TAMAÑO      │ OBSERVACIONES│");
        System.out.println("├─────────────────┼──────────────┼─────────────┼──────────────┤");
        
        // 2. AES solo (rápido pero problema de distribución de clave)
        try {
            long start = System.currentTimeMillis();
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, 
                new SecretKeySpec(aesKey.getEncoded(), "AES"), 
                new IvParameterSpec(iv));
            byte[] encrypted = cipher.doFinal(mensaje.getBytes(StandardCharsets.UTF_8));
            long time = System.currentTimeMillis() - start;
            
            System.out.printf("│ AES solo        │ %12d │ %11d │ Muy rápido   │%n", 
                time, encrypted.length);
        } catch (Exception e) {
            System.out.println("│ AES solo        │ ERROR                                   │");
        }
        
        // 3. RSA solo (limitado a ~245 bytes)
        String mensajeCorto = mensaje.substring(0, Math.min(100, mensaje.length()));
        try {
            long start = System.currentTimeMillis();
            byte[] keyBytes = Base64.getDecoder().decode(rsaKeys.publicKey);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(spec);
            
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encrypted = cipher.doFinal(mensajeCorto.getBytes(StandardCharsets.UTF_8));
            long time = System.currentTimeMillis() - start;
            
            System.out.printf("│ RSA solo (100c) │ %12d │ %11d │ Lento, límite│%n", 
                time, encrypted.length);
        } catch (Exception e) {
            System.out.println("│ RSA solo        │ ERROR - mensaje demasiado largo         │");
        }
        
        // 4. Híbrido (lo mejor de ambos)
        try {
            long start = System.currentTimeMillis();
            HybridEncryptedPackage pkg = hybridEncrypt(mensaje, rsaKeys.publicKey);
            long time = System.currentTimeMillis() - start;
            int totalSize = pkg.encryptedAESKey.length + pkg.iv.length + pkg.encryptedData.length;
            
            System.out.printf("│ Híbrido (full)  │ %12d │ %11d │ Óptimo       │%n", 
                time, totalSize);
        } catch (Exception e) {
            System.out.println("│ Híbrido         │ ERROR                                   │");
        }
        
        System.out.println("└─────────────────┴──────────────┴─────────────┴──────────────┘");
        
        System.out.println("\nCONCLUSIÓN:");
        System.out.println("✓ AES: Rápido, pero ¿cómo compartir la clave?");
        System.out.println("✓ RSA: Seguro para intercambio, pero lento y limitado");
        System.out.println("✓ HÍBRIDO: Combina lo mejor de ambos mundos");
    }
    
    /**
     * Información sobre cifrado híbrido
     */
    static void mostrarInformacion() {
        System.out.println("\n=== INFORMACIÓN: CIFRADO HÍBRIDO ===\n");
        
        System.out.println("¿QUÉ ES EL CIFRADO HÍBRIDO?");
        System.out.println("Combina cifrado simétrico (AES) y asimétrico (RSA)");
        System.out.println("para aprovechar las ventajas de ambos.\n");
        
        System.out.println("PROCESO DE CIFRADO:");
        System.out.println("1. Generar clave AES aleatoria (256 bits)");
        System.out.println("2. Cifrar DATOS con AES (rápido)");
        System.out.println("3. Cifrar CLAVE AES con RSA pública (seguro)");
        System.out.println("4. Enviar: [Clave AES cifrada] + [IV] + [Datos cifrados]\n");
        
        System.out.println("PROCESO DE DESCIFRADO:");
        System.out.println("1. Descifrar clave AES con RSA privada");
        System.out.println("2. Descifrar datos con la clave AES");
        System.out.println("3. Obtener texto plano\n");
        
        System.out.println("VENTAJAS:");
        System.out.println("✓ Seguridad de RSA para intercambio de clave");
        System.out.println("✓ Velocidad de AES para cifrado de datos");
        System.out.println("✓ Sin límite de tamaño (AES no tiene límite)");
        System.out.println("✓ Clave AES diferente cada vez (más seguro)\n");
        
        System.out.println("USOS EN EL MUNDO REAL:");
        System.out.println("- HTTPS/TLS: Navegación web segura");
        System.out.println("- S/MIME: Email cifrado");
        System.out.println("- PGP/GPG: Cifrado de archivos y emails");
        System.out.println("- VPN: Redes privadas virtuales");
        System.out.println("- Signal/WhatsApp: Mensajería cifrada\n");
        
        System.out.println("ESQUEMA TLS/SSL:");
        System.out.println("1. Cliente solicita conexión segura");
        System.out.println("2. Servidor envía certificado con clave RSA pública");
        System.out.println("3. Cliente genera clave de sesión (simétrica)");
        System.out.println("4. Cliente cifra clave de sesión con RSA pública");
        System.out.println("5. Servidor descifra con RSA privada");
        System.out.println("6. Ambos usan la clave de sesión para cifrar todo con AES");
    }
    
    // ==================== PROGRAMA PRINCIPAL ====================
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=".repeat(70));
        System.out.println("CIFRADO HÍBRIDO (AES + RSA)");
        System.out.println("=".repeat(70));
        
        while (true) {
            System.out.println("\n" + "=".repeat(70));
            System.out.println("MENÚ PRINCIPAL");
            System.out.println("=".repeat(70));
            System.out.println("1. Ejemplo básico");
            System.out.println("2. Demostración: Comunicación segura (Alice y Bob)");
            System.out.println("3. Cifrado de archivos");
            System.out.println("4. Comparación de algoritmos");
            System.out.println("5. Información sobre cifrado híbrido");
            System.out.println("0. Salir");
            System.out.print("\nSelecciona una opción: ");
            
            String opcion = scanner.nextLine().trim();
            
            switch (opcion) {
                case "1":
                    ejemploBasico();
                    break;
                    
                case "2":
                    demoComunicacionSegura();
                    break;
                    
                case "3":
                    ejemploCifradoArchivos();
                    break;
                    
                case "4":
                    comparacionAlgoritmos();
                    break;
                    
                case "5":
                    mostrarInformacion();
                    break;
                    
                case "0":
                    System.out.println("\n¡Hasta pronto!");
                    scanner.close();
                    return;
                    
                default:
                    System.out.println("Opción no válida");
            }
            
            System.out.println("\nPresiona ENTER para continuar...");
            scanner.nextLine();
        }
    }
}
