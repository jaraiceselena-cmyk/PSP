import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.*;
import java.util.*;
import javax.crypto.Cipher;

/**
 * EXAMEN PRÁCTICO - PREGUNTA 3 (3 PUNTOS)
 * Sistema de Mensajería Cifrada
 * 
 * AUTOR: [Nombre del alumno]
 * FECHA: [Fecha del examen]
 */
public class ExamenP3_MensajeriaCifrada {
    
    // ==================== CLASES DE MODELO ====================
    
    /**
     * Par de claves RSA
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
     * Usuario del sistema
     */
    static class User {
        String name;
        RSAKeyPair keys;
        List<SecureMessage> inbox;
        
        public User(String name, RSAKeyPair keys) {
            this.name = name;
            this.keys = keys;
            this.inbox = new ArrayList<>();
        }
    }
    
    /**
     * Mensaje seguro (cifrado y firmado)
     */
    static class SecureMessage {
        String encryptedMessage;  // Cifrado con clave pública del destinatario
        String signature;         // Firmado con clave privada del remitente
        String sender;
        String recipient;
        long timestamp;
        
        public SecureMessage(String encryptedMessage, String signature,
                           String sender, String recipient) {
            this.encryptedMessage = encryptedMessage;
            this.signature = signature;
            this.sender = sender;
            this.recipient = recipient;
            this.timestamp = System.currentTimeMillis();
        }
    }
    
    // ==================== USUARIOS ====================
    
    private static final Map<String, User> users = new HashMap<>();
    
    // ==================== CRIPTOGRAFÍA RSA ====================
    
    /**
     * Genera un par de claves RSA
     */
    static RSAKeyPair generateKeyPair(int keySize) {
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
     * Cifra texto con clave pública RSA
     */
    static String encrypt(String plainText, String base64PublicKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64PublicKey);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PublicKey publicKey = kf.generatePublic(spec);
            
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            
            byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);
            byte[] cipherBytes = cipher.doFinal(plainBytes);
            
            return Base64.getEncoder().encodeToString(cipherBytes);
            
        } catch (Exception e) {
            throw new RuntimeException("Error cifrando con RSA", e);
        }
    }
    
    /**
     * Descifra texto con clave privada RSA
     */
    static String decrypt(String cipherText, String base64PrivateKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PrivateKey privateKey = kf.generatePrivate(spec);
            
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            
            byte[] cipherBytes = Base64.getDecoder().decode(cipherText);
            byte[] plainBytes = cipher.doFinal(cipherBytes);
            
            return new String(plainBytes, StandardCharsets.UTF_8);
            
        } catch (Exception e) {
            throw new RuntimeException("Error descifrando con RSA", e);
        }
    }
    
    /**
     * Firma un mensaje con clave privada
     */
    static String sign(String message, String base64PrivateKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PrivateKey privateKey = kf.generatePrivate(spec);
            
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(message.getBytes(StandardCharsets.UTF_8));
            
            byte[] signatureBytes = signature.sign();
            return Base64.getEncoder().encodeToString(signatureBytes);
            
        } catch (Exception e) {
            throw new RuntimeException("Error firmando mensaje", e);
        }
    }
    
    /**
     * Verifica una firma con clave pública
     */
    static boolean verify(String message, String signatureBase64, String base64PublicKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64PublicKey);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PublicKey publicKey = kf.generatePublic(spec);
            
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(publicKey);
            signature.update(message.getBytes(StandardCharsets.UTF_8));
            
            byte[] signatureBytes = Base64.getDecoder().decode(signatureBase64);
            return signature.verify(signatureBytes);
            
        } catch (Exception e) {
            throw new RuntimeException("Error verificando firma", e);
        }
    }
    
    // ==================== FUNCIONALIDADES ====================
    
    /**
     * 1. GENERACIÓN DE USUARIOS (0.5 puntos)
     */
    static void generarUsuarios() {
        System.out.println("\n=== GENERANDO USUARIOS ===\n");
        
        // Generar Alice
        System.out.println("Generando claves para Alice...");
        RSAKeyPair aliceKeys = generateKeyPair(2048);
        User alice = new User("Alice", aliceKeys);
        users.put("Alice", alice);
        System.out.println("✓ Alice");
        System.out.println("  Clave pública: " + 
            aliceKeys.publicKey.substring(0, 50) + "...");
        
        // Generar Bob
        System.out.println("\nGenerando claves para Bob...");
        RSAKeyPair bobKeys = generateKeyPair(2048);
        User bob = new User("Bob", bobKeys);
        users.put("Bob", bob);
        System.out.println("✓ Bob");
        System.out.println("  Clave pública: " + 
            bobKeys.publicKey.substring(0, 50) + "...");
        
        System.out.println("\n✓ Usuarios generados correctamente");
    }
    
    /**
     * 2. ENVÍO DE MENSAJES (1.5 puntos)
     */
    static void enviarMensaje(Scanner scanner) {
        System.out.println("\n=== ENVIAR MENSAJE ===\n");
        
        if (users.isEmpty()) {
            System.out.println("✗ Primero debes generar los usuarios");
            return;
        }
        
        // Seleccionar remitente
        System.out.println("Remitente:");
        List<String> userList = new ArrayList<>(users.keySet());
        for (int i = 0; i < userList.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + userList.get(i));
        }
        System.out.print("Selecciona: ");
        int senderIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        
        if (senderIdx < 0 || senderIdx >= userList.size()) {
            System.out.println("✗ Opción inválida");
            return;
        }
        
        String senderName = userList.get(senderIdx);
        User sender = users.get(senderName);
        
        // Escribir mensaje
        System.out.print("\nMensaje: ");
        String message = scanner.nextLine();
        
        if (message.isEmpty()) {
            System.out.println("✗ Mensaje vacío");
            return;
        }
        
        // Seleccionar destinatario
        System.out.println("\nDestinatario:");
        for (int i = 0; i < userList.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + userList.get(i));
        }
        System.out.print("Selecciona: ");
        int recipientIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        
        if (recipientIdx < 0 || recipientIdx >= userList.size()) {
            System.out.println("✗ Opción inválida");
            return;
        }
        
        String recipientName = userList.get(recipientIdx);
        User recipient = users.get(recipientName);
        
        // Cifrar mensaje con clave pública del destinatario
        System.out.println("\nCifrando mensaje con clave pública de " + recipientName + "...");
        String encryptedMessage = encrypt(message, recipient.keys.publicKey);
        
        // Firmar mensaje original con clave privada del remitente
        System.out.println("Firmando con clave privada de " + senderName + "...");
        String signature = sign(message, sender.keys.privateKey);
        
        // Crear y enviar mensaje
        SecureMessage secureMessage = new SecureMessage(
            encryptedMessage,
            signature,
            senderName,
            recipientName
        );
        
        recipient.inbox.add(secureMessage);
        
        System.out.println("\n✓ Mensaje enviado");
        System.out.println("Mensaje cifrado: " + 
            encryptedMessage.substring(0, Math.min(50, encryptedMessage.length())) + "...");
    }
    
    /**
     * 3. LECTURA Y VERIFICACIÓN (1 punto)
     */
    static void leerMensajes(Scanner scanner) {
        System.out.println("\n=== LEER MENSAJES ===\n");
        
        if (users.isEmpty()) {
            System.out.println("✗ Primero debes generar los usuarios");
            return;
        }
        
        // Seleccionar usuario
        System.out.println("Usuario:");
        List<String> userList = new ArrayList<>(users.keySet());
        for (int i = 0; i < userList.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + userList.get(i));
        }
        System.out.print("Selecciona: ");
        int userIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        
        if (userIdx < 0 || userIdx >= userList.size()) {
            System.out.println("✗ Opción inválida");
            return;
        }
        
        String userName = userList.get(userIdx);
        User user = users.get(userName);
        
        if (user.inbox.isEmpty()) {
            System.out.println("\nNo hay mensajes para " + userName);
            return;
        }
        
        System.out.println("\nMENSAJES DE " + userName.toUpperCase() + 
            " (" + user.inbox.size() + "):\n");
        
        // Mostrar cada mensaje
        for (int i = 0; i < user.inbox.size(); i++) {
            SecureMessage msg = user.inbox.get(i);
            
            System.out.println("─".repeat(60));
            System.out.println("Mensaje #" + (i + 1));
            System.out.println("─".repeat(60));
            System.out.println("De: " + msg.sender);
            System.out.println("Fecha: " + new Date(msg.timestamp));
            
            try {
                // Descifrar mensaje con clave privada del destinatario
                System.out.println("\nDescifrando mensaje...");
                String decryptedMessage = decrypt(msg.encryptedMessage, user.keys.privateKey);
                
                // Verificar firma con clave pública del remitente
                System.out.println("Verificando firma...");
                User senderUser = users.get(msg.sender);
                boolean signatureValid = verify(decryptedMessage, msg.signature, 
                    senderUser.keys.publicKey);
                
                // Mostrar resultado
                System.out.println("\nMENSAJE:");
                System.out.println(decryptedMessage);
                System.out.println("\nFIRMA: " + (signatureValid ? "✓ VÁLIDA" : "✗ INVÁLIDA"));
                
                if (signatureValid) {
                    System.out.println("(El mensaje es auténtico y no ha sido modificado)");
                } else {
                    System.out.println("(⚠️  El mensaje ha sido modificado o la firma es incorrecta)");
                }
                
            } catch (Exception e) {
                System.out.println("\n✗ Error al descifrar/verificar: " + e.getMessage());
            }
            
            System.out.println("─".repeat(60));
            System.out.println();
        }
    }
    
    /**
     * Muestra información de los usuarios
     */
    static void verUsuarios() {
        System.out.println("\n=== USUARIOS DEL SISTEMA ===\n");
        
        if (users.isEmpty()) {
            System.out.println("No hay usuarios generados");
            return;
        }
        
        for (User user : users.values()) {
            System.out.println("Usuario: " + user.name);
            System.out.println("  Mensajes en bandeja: " + user.inbox.size());
            System.out.println("  Clave pública: " + 
                user.keys.publicKey.substring(0, 50) + "...");
            System.out.println();
        }
    }
    
    /**
     * EXTRA: Simula un ataque modificando el mensaje
     */
    static void simularAtaque(Scanner scanner) {
        System.out.println("\n=== SIMULACIÓN DE ATAQUE ===\n");
        System.out.println("Este ejemplo demuestra cómo la verificación de firma");
        System.out.println("detecta modificaciones en el mensaje\n");
        
        if (users.isEmpty()) {
            System.out.println("✗ Primero debes generar los usuarios");
            return;
        }
        
        // Enviar mensaje normal
        User alice = users.get("Alice");
        User bob = users.get("Bob");
        
        if (alice == null || bob == null) {
            System.out.println("✗ Se requieren usuarios Alice y Bob");
            return;
        }
        
        String mensajeOriginal = "Transferir 100 euros";
        System.out.println("Alice envía: \"" + mensajeOriginal + "\"");
        
        // Cifrar y firmar
        String cifrado = encrypt(mensajeOriginal, bob.keys.publicKey);
        String firma = sign(mensajeOriginal, alice.keys.privateKey);
        
        SecureMessage msg = new SecureMessage(cifrado, firma, "Alice", "Bob");
        bob.inbox.add(msg);
        
        System.out.println("✓ Mensaje enviado\n");
        
        // Simular ataque: descifrar, modificar y recifrar
        System.out.println("🔴 ATAQUE: Interceptando y modificando el mensaje...");
        String descifrado = decrypt(cifrado, bob.keys.privateKey);
        String mensajeModificado = descifrado.replace("100", "1000");
        String cifradoModificado = encrypt(mensajeModificado, bob.keys.publicKey);
        
        System.out.println("Mensaje modificado: \"" + mensajeModificado + "\"");
        System.out.println("Mensaje recifrado\n");
        
        // Reemplazar mensaje
        msg.encryptedMessage = cifradoModificado;
        
        // Bob intenta leer
        System.out.println("Bob recibe y descifra el mensaje:");
        String recibido = decrypt(msg.encryptedMessage, bob.keys.privateKey);
        System.out.println("  Contenido: \"" + recibido + "\"");
        
        // Verificar firma
        boolean firmaValida = verify(recibido, msg.signature, alice.keys.publicKey);
        System.out.println("  Verificación de firma: " + 
            (firmaValida ? "✓ VÁLIDA" : "✗ INVÁLIDA"));
        
        if (!firmaValida) {
            System.out.println("\n🛡️  ¡Ataque detectado!");
            System.out.println("La firma no coincide, el mensaje ha sido modificado");
        }
    }
    
    // ==================== PROGRAMA PRINCIPAL ====================
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=".repeat(70));
        System.out.println("EXAMEN PRÁCTICO - PREGUNTA 3");
        System.out.println("Sistema de Mensajería Cifrada");
        System.out.println("=".repeat(70));
        
        while (true) {
            System.out.println("\n=== SISTEMA DE MENSAJERÍA SEGURA ===");
            System.out.println("1. Generar usuarios (Alice y Bob)");
            System.out.println("2. Enviar mensaje");
            System.out.println("3. Leer mensajes");
            System.out.println("4. Ver usuarios");
            System.out.println("5. EXTRA: Simular ataque");
            System.out.println("0. Salir");
            System.out.print("\nOpción: ");
            
            String opcion = scanner.nextLine().trim();
            
            try {
                switch (opcion) {
                    case "1":
                        generarUsuarios();
                        break;
                        
                    case "2":
                        enviarMensaje(scanner);
                        break;
                        
                    case "3":
                        leerMensajes(scanner);
                        break;
                        
                    case "4":
                        verUsuarios();
                        break;
                        
                    case "5":
                        simularAtaque(scanner);
                        break;
                        
                    case "0":
                        System.out.println("\n¡Hasta pronto!");
                        scanner.close();
                        return;
                        
                    default:
                        System.out.println("Opción no válida");
                }
            } catch (Exception e) {
                System.out.println("\n✗ Error: " + e.getMessage());
            }
        }
    }
}
