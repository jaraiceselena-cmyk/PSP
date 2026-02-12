import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * EJERCICIO COMPLETO: Sistema de Mensajería Segura Concurrente
 * 
 * Combina:
 * - Cifrado Híbrido (AES + RSA)
 * - Programación Multihilo
 * - Sincronización de hilos
 * - Pool de hilos (ExecutorService)
 * - Colecciones concurrentes
 * 
 * ESCENARIO:
 * Sistema de chat seguro donde múltiples usuarios pueden:
 * - Enviar mensajes cifrados simultáneamente
 * - Recibir mensajes en tiempo real
 * - Procesar cifrado/descifrado en paralelo
 * - Compartir un servidor central thread-safe
 * 
 * CONCEPTOS DE HILOS:
 * - Thread, Runnable, ExecutorService
 * - synchronized, ReentrantLock
 * - ConcurrentHashMap, BlockingQueue
 * - AtomicInteger
 * - Thread pools
 * 
 * CONCEPTOS DE SEGURIDAD:
 * - Cifrado híbrido (AES + RSA)
 * - Intercambio seguro de claves
 * - Firma digital
 * - Verificación de integridad
 */
public class Ejercicio_MensajeriaSeguraConcurrente {
    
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
     * Mensaje cifrado
     */
    static class SecureMessage {
        String sender;
        String recipient;
        byte[] encryptedAESKey;
        byte[] encryptedData;
        byte[] iv;
        String signature;
        LocalDateTime timestamp;
        long messageId;
        
        public SecureMessage(String sender, String recipient, byte[] encryptedAESKey,
                           byte[] encryptedData, byte[] iv, String signature, long messageId) {
            this.sender = sender;
            this.recipient = recipient;
            this.encryptedAESKey = encryptedAESKey;
            this.encryptedData = encryptedData;
            this.iv = iv;
            this.signature = signature;
            this.timestamp = LocalDateTime.now();
            this.messageId = messageId;
        }
    }
    
    /**
     * Usuario del sistema
     */
    static class User {
        String username;
        RSAKeyPair keys;
        BlockingQueue<SecureMessage> inbox;
        AtomicInteger messagesReceived;
        AtomicInteger messagesSent;
        
        public User(String username) {
            this.username = username;
            this.keys = CryptoUtils.generateRSAKeyPair(2048);
            this.inbox = new LinkedBlockingQueue<>();
            this.messagesReceived = new AtomicInteger(0);
            this.messagesSent = new AtomicInteger(0);
        }
    }
    
    // ==================== SERVIDOR CENTRAL (Thread-Safe) ====================
    
    /**
     * Servidor de mensajería con sincronización thread-safe
     */
    static class SecureMessageServer {
        private final ConcurrentHashMap<String, User> users;
        private final AtomicInteger messageIdCounter;
        private final ReentrantLock serverLock;
        private final List<SecureMessage> messageHistory;
        private final ExecutorService encryptionPool;
        private final ExecutorService deliveryPool;
        
        public SecureMessageServer() {
            this.users = new ConcurrentHashMap<>();
            this.messageIdCounter = new AtomicInteger(0);
            this.serverLock = new ReentrantLock();
            this.messageHistory = Collections.synchronizedList(new ArrayList<>());
            
            // Pool de hilos para cifrado (CPU-intensive)
            this.encryptionPool = Executors.newFixedThreadPool(4);
            
            // Pool de hilos para entrega (I/O-intensive)
            this.deliveryPool = Executors.newFixedThreadPool(8);
        }
        
        /**
         * Registra un usuario en el servidor (thread-safe)
         */
        public void registerUser(User user) {
            users.put(user.username, user);
            System.out.println("✓ Usuario registrado: " + user.username);
        }
        
        /**
         * Envía un mensaje de forma asíncrona (retorna Future)
         */
        public Future<Boolean> sendMessageAsync(String sender, String recipient, String message) {
            return encryptionPool.submit(() -> {
                try {
                    User senderUser = users.get(sender);
                    User recipientUser = users.get(recipient);
                    
                    if (senderUser == null || recipientUser == null) {
                        System.out.println("✗ Usuario no encontrado: " + 
                            (senderUser == null ? sender : recipient));
                        return false;
                    }
                    
                    // Cifrar mensaje (operación costosa)
                    long startEncrypt = System.currentTimeMillis();
                    
                    // 1. Generar clave AES
                    SecretKey aesKey = CryptoUtils.generateAESKey();
                    byte[] iv = CryptoUtils.generateIV();
                    
                    // 2. Cifrar datos con AES
                    byte[] encryptedData = CryptoUtils.encryptAES(message, aesKey, iv);
                    
                    // 3. Cifrar clave AES con RSA pública del receptor
                    byte[] encryptedAESKey = CryptoUtils.encryptRSA(
                        aesKey.getEncoded(), 
                        recipientUser.keys.publicKey
                    );
                    
                    // 4. Firmar mensaje con clave privada del emisor
                    String signature = CryptoUtils.sign(message, senderUser.keys.privateKey);
                    
                    long encryptTime = System.currentTimeMillis() - startEncrypt;
                    
                    // 5. Crear mensaje seguro
                    long messageId = messageIdCounter.incrementAndGet();
                    SecureMessage secureMsg = new SecureMessage(
                        sender, recipient, encryptedAESKey, encryptedData, 
                        iv, signature, messageId
                    );
                    
                    // 6. Guardar en historial (thread-safe)
                    messageHistory.add(secureMsg);
                    
                    // 7. Entregar al destinatario (asíncrono)
                    deliveryPool.submit(() -> {
                        recipientUser.inbox.put(secureMsg);
                        recipientUser.messagesReceived.incrementAndGet();
                    });
                    
                    senderUser.messagesSent.incrementAndGet();
                    
                    System.out.printf("[Thread-%s] Mensaje #%d cifrado en %d ms: %s → %s%n",
                        Thread.currentThread().getId(), messageId, encryptTime, sender, recipient);
                    
                    return true;
                    
                } catch (Exception e) {
                    System.err.println("✗ Error enviando mensaje: " + e.getMessage());
                    return false;
                }
            });
        }
        
        /**
         * Procesa mensajes entrantes de un usuario (worker thread)
         */
        public void startMessageProcessor(String username) {
            User user = users.get(username);
            if (user == null) return;
            
            Thread processor = new Thread(() -> {
                System.out.println("⚙️  Procesador de mensajes iniciado para: " + username);
                
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        // Esperar mensaje (bloqueante)
                        SecureMessage msg = user.inbox.poll(100, TimeUnit.MILLISECONDS);
                        
                        if (msg != null) {
                            // Descifrar mensaje (operación costosa)
                            long startDecrypt = System.currentTimeMillis();
                            
                            // 1. Descifrar clave AES con RSA privada
                            byte[] aesKeyBytes = CryptoUtils.decryptRSA(
                                msg.encryptedAESKey, 
                                user.keys.privateKey
                            );
                            SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");
                            
                            // 2. Descifrar datos con AES
                            String decryptedMessage = CryptoUtils.decryptAES(
                                msg.encryptedData, 
                                aesKey, 
                                msg.iv
                            );
                            
                            // 3. Verificar firma
                            User sender = users.get(msg.sender);
                            boolean signatureValid = CryptoUtils.verify(
                                decryptedMessage, 
                                msg.signature, 
                                sender.keys.publicKey
                            );
                            
                            long decryptTime = System.currentTimeMillis() - startDecrypt;
                            
                            // 4. Mostrar mensaje
                            System.out.printf("%n[%s] 📨 Nuevo mensaje #%d (descifrado en %d ms):%n",
                                username, msg.messageId, decryptTime);
                            System.out.printf("   De: %s | Hora: %s%n",
                                msg.sender, 
                                msg.timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                            System.out.printf("   Mensaje: %s%n", decryptedMessage);
                            System.out.printf("   Firma: %s%n%n", 
                                signatureValid ? "✓ VÁLIDA" : "✗ INVÁLIDA");
                        }
                        
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    } catch (Exception e) {
                        System.err.println("Error procesando mensaje: " + e.getMessage());
                    }
                }
                
                System.out.println("⚙️  Procesador de mensajes detenido para: " + username);
            });
            
            processor.setDaemon(true);
            processor.start();
        }
        
        /**
         * Muestra estadísticas del servidor
         */
        public void showStats() {
            serverLock.lock();
            try {
                System.out.println("\n" + "=".repeat(70));
                System.out.println("ESTADÍSTICAS DEL SERVIDOR");
                System.out.println("=".repeat(70));
                
                System.out.println("\nUSUARIOS REGISTRADOS: " + users.size());
                System.out.printf("%-20s %-15s %-15s%n", "USUARIO", "ENVIADOS", "RECIBIDOS");
                System.out.println("-".repeat(50));
                
                users.values().forEach(user -> {
                    System.out.printf("%-20s %-15d %-15d%n",
                        user.username,
                        user.messagesSent.get(),
                        user.messagesReceived.get()
                    );
                });
                
                System.out.println("\nMENSAJES TOTALES: " + messageHistory.size());
                System.out.println("ID ACTUAL: " + messageIdCounter.get());
                
            } finally {
                serverLock.unlock();
            }
        }
        
        /**
         * Cierra el servidor limpiamente
         */
        public void shutdown() {
            System.out.println("\n🔴 Cerrando servidor...");
            encryptionPool.shutdown();
            deliveryPool.shutdown();
            
            try {
                if (!encryptionPool.awaitTermination(5, TimeUnit.SECONDS)) {
                    encryptionPool.shutdownNow();
                }
                if (!deliveryPool.awaitTermination(5, TimeUnit.SECONDS)) {
                    deliveryPool.shutdownNow();
                }
            } catch (InterruptedException e) {
                encryptionPool.shutdownNow();
                deliveryPool.shutdownNow();
            }
            
            System.out.println("✓ Servidor cerrado");
        }
    }
    
    // ==================== UTILIDADES CRIPTOGRÁFICAS ====================
    
    static class CryptoUtils {
        
        public static RSAKeyPair generateRSAKeyPair(int keySize) {
            try {
                KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
                keyGen.initialize(keySize);
                KeyPair pair = keyGen.generateKeyPair();
                
                return new RSAKeyPair(
                    Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded()),
                    Base64.getEncoder().encodeToString(pair.getPublic().getEncoded())
                );
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException("Error generando claves RSA", e);
            }
        }
        
        public static SecretKey generateAESKey() {
            try {
                KeyGenerator keyGen = KeyGenerator.getInstance("AES");
                keyGen.init(256);
                return keyGen.generateKey();
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException("Error generando clave AES", e);
            }
        }
        
        public static byte[] generateIV() {
            byte[] iv = new byte[16];
            new SecureRandom().nextBytes(iv);
            return iv;
        }
        
        public static byte[] encryptAES(String plainText, SecretKey key, byte[] iv) {
            try {
                Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
                return cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) {
                throw new RuntimeException("Error cifrando con AES", e);
            }
        }
        
        public static String decryptAES(byte[] cipherText, SecretKey key, byte[] iv) {
            try {
                Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
                byte[] decrypted = cipher.doFinal(cipherText);
                return new String(decrypted, StandardCharsets.UTF_8);
            } catch (Exception e) {
                throw new RuntimeException("Error descifrando con AES", e);
            }
        }
        
        public static byte[] encryptRSA(byte[] data, String base64PublicKey) {
            try {
                byte[] keyBytes = Base64.getDecoder().decode(base64PublicKey);
                X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
                PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(spec);
                
                Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                cipher.init(Cipher.ENCRYPT_MODE, publicKey);
                return cipher.doFinal(data);
            } catch (Exception e) {
                throw new RuntimeException("Error cifrando con RSA", e);
            }
        }
        
        public static byte[] decryptRSA(byte[] cipherText, String base64PrivateKey) {
            try {
                byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);
                PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
                PrivateKey privateKey = KeyFactory.getInstance("RSA").generatePrivate(spec);
                
                Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                cipher.init(Cipher.DECRYPT_MODE, privateKey);
                return cipher.doFinal(cipherText);
            } catch (Exception e) {
                throw new RuntimeException("Error descifrando con RSA", e);
            }
        }
        
        public static String sign(String message, String base64PrivateKey) {
            try {
                byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);
                PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
                PrivateKey privateKey = KeyFactory.getInstance("RSA").generatePrivate(spec);
                
                Signature signature = Signature.getInstance("SHA256withRSA");
                signature.initSign(privateKey);
                signature.update(message.getBytes(StandardCharsets.UTF_8));
                
                return Base64.getEncoder().encodeToString(signature.sign());
            } catch (Exception e) {
                throw new RuntimeException("Error firmando mensaje", e);
            }
        }
        
        public static boolean verify(String message, String signatureBase64, String base64PublicKey) {
            try {
                byte[] keyBytes = Base64.getDecoder().decode(base64PublicKey);
                X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
                PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(spec);
                
                Signature signature = Signature.getInstance("SHA256withRSA");
                signature.initVerify(publicKey);
                signature.update(message.getBytes(StandardCharsets.UTF_8));
                
                byte[] signatureBytes = Base64.getDecoder().decode(signatureBase64);
                return signature.verify(signatureBytes);
            } catch (Exception e) {
                return false;
            }
        }
    }
    
    // ==================== SIMULACIONES ====================
    
    /**
     * Simulación 1: Chat básico con 3 usuarios
     */
    static void simulacionChatBasico() throws Exception {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("SIMULACIÓN 1: Chat Básico con 3 Usuarios");
        System.out.println("=".repeat(70));
        
        SecureMessageServer server = new SecureMessageServer();
        
        // Crear usuarios
        System.out.println("\n1. Registrando usuarios...");
        User alice = new User("Alice");
        User bob = new User("Bob");
        User charlie = new User("Charlie");
        
        server.registerUser(alice);
        server.registerUser(bob);
        server.registerUser(charlie);
        
        // Iniciar procesadores de mensajes
        System.out.println("\n2. Iniciando procesadores de mensajes...");
        server.startMessageProcessor("Alice");
        server.startMessageProcessor("Bob");
        server.startMessageProcessor("Charlie");
        
        Thread.sleep(500);
        
        // Enviar mensajes
        System.out.println("\n3. Enviando mensajes...\n");
        
        server.sendMessageAsync("Alice", "Bob", "Hola Bob, ¿cómo estás?");
        Thread.sleep(200);
        
        server.sendMessageAsync("Bob", "Alice", "¡Hola Alice! Todo bien, ¿y tú?");
        Thread.sleep(200);
        
        server.sendMessageAsync("Charlie", "Alice", "Hola Alice, necesito hablar contigo");
        Thread.sleep(200);
        
        server.sendMessageAsync("Alice", "Charlie", "Hola Charlie, dime");
        Thread.sleep(200);
        
        server.sendMessageAsync("Bob", "Charlie", "Charlie, ¿vienes a la reunión?");
        
        // Esperar procesamiento
        Thread.sleep(2000);
        
        // Mostrar estadísticas
        server.showStats();
        
        server.shutdown();
    }
    
    /**
     * Simulación 2: Envío masivo concurrente
     */
    static void simulacionEnvioMasivo() throws Exception {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("SIMULACIÓN 2: Envío Masivo Concurrente");
        System.out.println("=".repeat(70));
        
        SecureMessageServer server = new SecureMessageServer();
        
        // Crear 10 usuarios
        System.out.println("\n1. Registrando 10 usuarios...");
        List<User> userList = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            User user = new User("User" + i);
            server.registerUser(user);
            server.startMessageProcessor("User" + i);
            userList.add(user);
        }
        
        Thread.sleep(500);
        
        // Enviar 50 mensajes simultáneos
        System.out.println("\n2. Enviando 50 mensajes simultáneamente...\n");
        
        long startTime = System.currentTimeMillis();
        List<Future<Boolean>> futures = new ArrayList<>();
        Random random = new Random();
        
        for (int i = 0; i < 50; i++) {
            int senderIdx = random.nextInt(10);
            int recipientIdx = random.nextInt(10);
            
            // Asegurar que no se envíe a sí mismo
            while (recipientIdx == senderIdx) {
                recipientIdx = random.nextInt(10);
            }
            
            String sender = "User" + (senderIdx + 1);
            String recipient = "User" + (recipientIdx + 1);
            String message = "Mensaje #" + (i + 1) + " de " + sender + " para " + recipient;
            
            Future<Boolean> future = server.sendMessageAsync(sender, recipient, message);
            futures.add(future);
        }
        
        // Esperar a que todos los mensajes se procesen
        int successful = 0;
        for (Future<Boolean> future : futures) {
            if (future.get()) {
                successful++;
            }
        }
        
        long totalTime = System.currentTimeMillis() - startTime;
        
        // Esperar a que se entreguen y descifren
        Thread.sleep(3000);
        
        System.out.println("\n" + "=".repeat(70));
        System.out.println("RESULTADOS:");
        System.out.println("  Mensajes enviados: " + successful + "/50");
        System.out.println("  Tiempo total: " + totalTime + " ms");
        System.out.println("  Promedio por mensaje: " + (totalTime / 50.0) + " ms");
        System.out.println("=".repeat(70));
        
        server.showStats();
        server.shutdown();
    }
    
    /**
     * Simulación 3: Benchmark de rendimiento
     */
    static void simulacionBenchmark() throws Exception {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("SIMULACIÓN 3: Benchmark de Rendimiento");
        System.out.println("=".repeat(70));
        
        SecureMessageServer server = new SecureMessageServer();
        
        // Crear 2 usuarios
        User sender = new User("Sender");
        User receiver = new User("Receiver");
        server.registerUser(sender);
        server.registerUser(receiver);
        server.startMessageProcessor("Receiver");
        
        Thread.sleep(500);
        
        // Probar con diferentes tamaños de mensaje
        int[] messageSizes = {100, 500, 1000, 5000, 10000};
        
        System.out.println("\n┌─────────────────┬──────────────┬─────────────────┐");
        System.out.println("│ TAMAÑO MENSAJE  │ TIEMPO (ms)  │ MSGS/SEGUNDO    │");
        System.out.println("├─────────────────┼──────────────┼─────────────────┤");
        
        for (int size : messageSizes) {
            StringBuilder msgBuilder = new StringBuilder();
            for (int i = 0; i < size; i++) {
                msgBuilder.append("x");
            }
            String message = msgBuilder.toString();
            
            // Enviar 10 mensajes y medir tiempo
            long start = System.currentTimeMillis();
            List<Future<Boolean>> futures = new ArrayList<>();
            
            for (int i = 0; i < 10; i++) {
                futures.add(server.sendMessageAsync("Sender", "Receiver", message));
            }
            
            // Esperar a que todos terminen
            for (Future<Boolean> future : futures) {
                future.get();
            }
            
            long totalTime = System.currentTimeMillis() - start;
            double avgTime = totalTime / 10.0;
            double msgsPerSecond = 1000.0 / avgTime;
            
            System.out.printf("│ %-15s │ %12.2f │ %15.2f │%n", 
                size + " chars", avgTime, msgsPerSecond);
        }
        
        System.out.println("└─────────────────┴──────────────┴─────────────────┘");
        
        Thread.sleep(1000);
        server.shutdown();
    }
    
    /**
     * Demo interactiva
     */
    static void demoInteractiva() throws Exception {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("DEMO INTERACTIVA: Chat Seguro");
        System.out.println("=".repeat(70));
        
        Scanner scanner = new Scanner(System.in);
        SecureMessageServer server = new SecureMessageServer();
        
        // Crear usuarios predefinidos
        System.out.println("\nCreando usuarios: Alice, Bob, Charlie...");
        server.registerUser(new User("Alice"));
        server.registerUser(new User("Bob"));
        server.registerUser(new User("Charlie"));
        
        server.startMessageProcessor("Alice");
        server.startMessageProcessor("Bob");
        server.startMessageProcessor("Charlie");
        
        Thread.sleep(500);
        
        System.out.println("\n✓ Sistema listo");
        System.out.println("\nComandos:");
        System.out.println("  send <remitente> <destinatario> <mensaje>");
        System.out.println("  stats - Ver estadísticas");
        System.out.println("  exit - Salir");
        
        while (true) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim();
            
            if (input.equals("exit")) {
                break;
            } else if (input.equals("stats")) {
                server.showStats();
            } else if (input.startsWith("send ")) {
                String[] parts = input.split(" ", 4);
                if (parts.length == 4) {
                    server.sendMessageAsync(parts[1], parts[2], parts[3]);
                } else {
                    System.out.println("Uso: send <remitente> <destinatario> <mensaje>");
                }
            } else {
                System.out.println("Comando no reconocido");
            }
        }
        
        server.shutdown();
    }
    
    // ==================== PROGRAMA PRINCIPAL ====================
    
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=".repeat(70));
        System.out.println("SISTEMA DE MENSAJERÍA SEGURA CONCURRENTE");
        System.out.println("Cifrado Híbrido (AES+RSA) + Multithreading");
        System.out.println("=".repeat(70));
        
        while (true) {
            System.out.println("\n" + "=".repeat(70));
            System.out.println("MENÚ PRINCIPAL");
            System.out.println("=".repeat(70));
            System.out.println("1. Simulación: Chat básico (3 usuarios)");
            System.out.println("2. Simulación: Envío masivo concurrente (50 mensajes)");
            System.out.println("3. Simulación: Benchmark de rendimiento");
            System.out.println("4. Demo interactiva");
            System.out.println("5. Información técnica");
            System.out.println("0. Salir");
            System.out.print("\nSelecciona una opción: ");
            
            String opcion = scanner.nextLine().trim();
            
            switch (opcion) {
                case "1":
                    simulacionChatBasico();
                    break;
                    
                case "2":
                    simulacionEnvioMasivo();
                    break;
                    
                case "3":
                    simulacionBenchmark();
                    break;
                    
                case "4":
                    demoInteractiva();
                    break;
                    
                case "5":
                    mostrarInformacionTecnica();
                    break;
                    
                case "0":
                    System.out.println("\n¡Hasta pronto!");
                    return;
                    
                default:
                    System.out.println("Opción no válida");
            }
        }
    }
    
    static void mostrarInformacionTecnica() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("INFORMACIÓN TÉCNICA");
        System.out.println("=".repeat(70));
        
        System.out.println("\nARQUITECTURA DEL SISTEMA:");
        System.out.println("├─ SecureMessageServer (Servidor central thread-safe)");
        System.out.println("│  ├─ ConcurrentHashMap<String, User> (usuarios)");
        System.out.println("│  ├─ ExecutorService (pool de cifrado - 4 threads)");
        System.out.println("│  ├─ ExecutorService (pool de entrega - 8 threads)");
        System.out.println("│  ├─ AtomicInteger (contador de mensajes)");
        System.out.println("│  └─ ReentrantLock (sincronización)");
        System.out.println("│");
        System.out.println("├─ User");
        System.out.println("│  ├─ RSAKeyPair (claves pública/privada)");
        System.out.println("│  ├─ BlockingQueue<SecureMessage> (inbox)");
        System.out.println("│  └─ AtomicInteger (contadores)");
        System.out.println("│");
        System.out.println("└─ Worker Threads");
        System.out.println("   ├─ Encryption threads (cifran mensajes)");
        System.out.println("   ├─ Delivery threads (entregan mensajes)");
        System.out.println("   └─ Processor threads (descifran y muestran)");
        
        System.out.println("\nFLUJO DE ENVÍO DE MENSAJE:");
        System.out.println("1. Cliente llama sendMessageAsync()");
        System.out.println("2. Se submite tarea al pool de cifrado");
        System.out.println("3. Thread del pool:");
        System.out.println("   a) Genera clave AES aleatoria");
        System.out.println("   b) Cifra mensaje con AES (rápido)");
        System.out.println("   c) Cifra clave AES con RSA pública (seguro)");
        System.out.println("   d) Firma mensaje con RSA privada");
        System.out.println("4. Se submite entrega al pool de delivery");
        System.out.println("5. Thread de delivery pone mensaje en inbox del receptor");
        System.out.println("6. Processor thread del receptor:");
        System.out.println("   a) Toma mensaje de BlockingQueue");
        System.out.println("   b) Descifra clave AES con RSA privada");
        System.out.println("   c) Descifra mensaje con AES");
        System.out.println("   d) Verifica firma con RSA pública");
        System.out.println("   e) Muestra mensaje");
        
        System.out.println("\nCONCEPTOS DE CONCURRENCIA USADOS:");
        System.out.println("✓ ExecutorService - Pools de threads");
        System.out.println("✓ Future<T> - Resultados asíncronos");
        System.out.println("✓ BlockingQueue - Cola thread-safe con bloqueo");
        System.out.println("✓ ConcurrentHashMap - Mapa thread-safe");
        System.out.println("✓ AtomicInteger - Contadores atómicos");
        System.out.println("✓ ReentrantLock - Locks reentrantes");
        System.out.println("✓ synchronized - Sincronización");
        System.out.println("✓ Thread.interrupt() - Interrupción cooperativa");
        
        System.out.println("\nCONCEPTOS DE SEGURIDAD USADOS:");
        System.out.println("✓ Cifrado híbrido (AES + RSA)");
        System.out.println("✓ Generación de claves aleatorias");
        System.out.println("✓ Firma digital (SHA256withRSA)");
        System.out.println("✓ Verificación de integridad");
        System.out.println("✓ IV aleatorio por mensaje");
        
        System.out.println("\nVENTAJAS DE ESTE DISEÑO:");
        System.out.println("✓ Escalable - Múltiples usuarios simultáneos");
        System.out.println("✓ Rápido - Procesamiento paralelo");
        System.out.println("✓ Seguro - Cifrado de extremo a extremo");
        System.out.println("✓ Robusto - Manejo de errores y sincronización");
        System.out.println("✓ Asíncrono - No bloquea el hilo principal");
    }
}
