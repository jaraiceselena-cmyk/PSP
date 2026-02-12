import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * EXAMEN PRÁCTICO - PREGUNTA 1 (3 PUNTOS)
 * Sistema de Registro y Login Seguro
 * 
 * AUTOR: [Nombre del alumno]
 * FECHA: [Fecha del examen]
 */
public class ExamenP1_AutenticacionSegura {
    
    // ==================== CLASES DE MODELO ====================
    
    /**
     * Representa las credenciales de un usuario
     */
    static class UserCredential {
        String username;
        String email;
        String passwordHash; // salt + hash en Base64
        
        public UserCredential(String username, String email, String passwordHash) {
            this.username = username;
            this.email = email;
            this.passwordHash = passwordHash;
        }
    }
    
    /**
     * Representa un token de sesión
     */
    static class SessionToken {
        String token;
        long timestamp;
        String username;
        
        public SessionToken(String token, long timestamp, String username) {
            this.token = token;
            this.timestamp = timestamp;
            this.username = username;
        }
    }
    
    // ==================== ALMACENAMIENTO ====================
    
    // Base de datos simulada
    private static final Map<String, UserCredential> usuarios = new HashMap<>();
    private static final List<SessionToken> tokens = new ArrayList<>();
    
    // ==================== UTILIDADES CRIPTOGRÁFICAS ====================
    
    /**
     * Genera un salt aleatorio de 32 bytes
     */
    static byte[] generateSalt() {
        byte[] salt = new byte[32];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);
        return salt;
    }
    
    /**
     * Genera hash de contraseña con PBKDF2
     */
    static byte[] hashPassword(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                1000,  // 1000 iteraciones
                256    // 256 bits de longitud
            );
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error generando hash de contraseña", e);
        }
    }
    
    /**
     * Genera hash SHA-256
     */
    static String hashSHA256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generando hash SHA-256", e);
        }
    }
    
    /**
     * Valida formato de email
     */
    static boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }
    
    // ==================== FUNCIONALIDADES ====================
    
    /**
     * 1. REGISTRO DE USUARIOS (1 punto)
     */
    static void registrarUsuario(Scanner scanner) {
        System.out.println("\n=== REGISTRO DE USUARIO ===\n");
        
        // Solicitar nombre de usuario
        System.out.print("Usuario: ");
        String username = scanner.nextLine().trim();
        
        // Verificar que no exista
        if (usuarios.containsKey(username)) {
            System.out.println("✗ Error: El usuario ya existe");
            return;
        }
        
        // Solicitar email
        String email;
        while (true) {
            System.out.print("Email: ");
            email = scanner.nextLine().trim();
            
            if (isValidEmail(email)) {
                break;
            } else {
                System.out.println("✗ Email inválido. Debe contener @ y .");
            }
        }
        
        // Solicitar y confirmar contraseña
        String password;
        while (true) {
            System.out.print("Contraseña: ");
            password = scanner.nextLine();
            
            System.out.print("Confirmar contraseña: ");
            String confirm = scanner.nextLine();
            
            if (password.equals(confirm)) {
                break;
            } else {
                System.out.println("✗ Las contraseñas no coinciden. Inténtalo de nuevo.\n");
            }
        }
        
        // Generar salt y hash
        byte[] salt = generateSalt();
        byte[] hash = hashPassword(password, salt);
        
        // Combinar salt + hash
        byte[] combined = new byte[64]; // 32 bytes salt + 32 bytes hash
        System.arraycopy(salt, 0, combined, 0, 32);
        System.arraycopy(hash, 0, combined, 32, 32);
        
        // Codificar en Base64
        String passwordHash = Base64.getEncoder().encodeToString(combined);
        
        // Crear y guardar credencial
        UserCredential credential = new UserCredential(username, email, passwordHash);
        usuarios.put(username, credential);
        
        // Mostrar confirmación (SIN contraseña)
        System.out.println("\n✓ Usuario registrado correctamente");
        System.out.println("Datos:");
        System.out.println("  Usuario: " + username);
        System.out.println("  Email: " + email);
    }
    
    /**
     * 2. INICIO DE SESIÓN (1 punto)
     */
    static void iniciarSesion(Scanner scanner) {
        System.out.println("\n=== INICIO DE SESIÓN ===\n");
        
        int intentos = 3;
        
        while (intentos > 0) {
            // Solicitar credenciales
            System.out.print("Usuario: ");
            String username = scanner.nextLine().trim();
            
            System.out.print("Contraseña: ");
            String password = scanner.nextLine();
            
            // Verificar si el usuario existe
            if (!usuarios.containsKey(username)) {
                // Simular validación para evitar timing attacks
                byte[] fakeSalt = generateSalt();
                hashPassword(password, fakeSalt);
                
                intentos--;
                System.out.println("\n✗ Credenciales incorrectas");
                if (intentos > 0) {
                    System.out.println("Intentos restantes: " + intentos + "\n");
                }
                continue;
            }
            
            // Recuperar credencial
            UserCredential credential = usuarios.get(username);
            
            // Extraer salt y hash almacenados
            byte[] stored = Base64.getDecoder().decode(credential.passwordHash);
            byte[] salt = new byte[32];
            byte[] hash = new byte[32];
            System.arraycopy(stored, 0, salt, 0, 32);
            System.arraycopy(stored, 32, hash, 0, 32);
            
            // Calcular hash de la contraseña ingresada
            byte[] checkHash = hashPassword(password, salt);
            
            // Comparar hashes
            boolean match = Arrays.equals(hash, checkHash);
            
            if (match) {
                // Login exitoso - generar token
                long timestamp = System.currentTimeMillis();
                String tokenData = username + ":" + timestamp;
                String token = hashSHA256(tokenData);
                
                // Guardar token
                SessionToken sessionToken = new SessionToken(token, timestamp, username);
                tokens.add(sessionToken);
                
                // Mostrar éxito
                System.out.println("\n✓ Login exitoso");
                System.out.println("Token de sesión: " + token);
                return;
            } else {
                intentos--;
                System.out.println("\n✗ Credenciales incorrectas");
                if (intentos > 0) {
                    System.out.println("Intentos restantes: " + intentos + "\n");
                }
            }
        }
        
        System.out.println("\n⚠️  Número máximo de intentos alcanzado");
    }
    
    /**
     * 3. VERIFICACIÓN DE SESIÓN (1 punto)
     */
    static void verificarSesion(Scanner scanner) {
        System.out.println("\n=== VERIFICAR TOKEN DE SESIÓN ===\n");
        
        System.out.print("Introduce el token: ");
        String token = scanner.nextLine().trim();
        
        System.out.print("Introduce el usuario: ");
        String username = scanner.nextLine().trim();
        
        // Buscar token
        SessionToken found = null;
        for (SessionToken st : tokens) {
            if (st.token.equals(token) && st.username.equals(username)) {
                found = st;
                break;
            }
        }
        
        if (found == null) {
            System.out.println("\n✗ Token no encontrado o usuario incorrecto");
            return;
        }
        
        // Verificar expiración (5 minutos = 300000 ms)
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - found.timestamp;
        long fiveMinutes = 5 * 60 * 1000;
        
        if (elapsed > fiveMinutes) {
            System.out.println("\n✗ Token expirado");
            System.out.println("El token tiene " + (elapsed / 1000) + " segundos");
            System.out.println("Tiempo máximo: 300 segundos (5 minutos)");
            return;
        }
        
        // Verificar integridad del token
        String tokenData = username + ":" + found.timestamp;
        String calculatedToken = hashSHA256(tokenData);
        
        if (calculatedToken.equals(token)) {
            long remainingSeconds = (fiveMinutes - elapsed) / 1000;
            System.out.println("\n✓ Token válido");
            System.out.println("Usuario: " + username);
            System.out.println("Tiempo restante: " + remainingSeconds + " segundos");
        } else {
            System.out.println("\n✗ Token inválido (no coincide con los datos)");
        }
    }
    
    /**
     * Muestra estadísticas del sistema
     */
    static void mostrarEstadisticas() {
        System.out.println("\n=== ESTADÍSTICAS DEL SISTEMA ===\n");
        System.out.println("Usuarios registrados: " + usuarios.size());
        System.out.println("Tokens de sesión activos: " + tokens.size());
        
        if (!usuarios.isEmpty()) {
            System.out.println("\nUsuarios:");
            for (String username : usuarios.keySet()) {
                System.out.println("  - " + username);
            }
        }
    }
    
    // ==================== PROGRAMA PRINCIPAL ====================
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=".repeat(70));
        System.out.println("EXAMEN PRÁCTICO - PREGUNTA 1");
        System.out.println("Sistema de Registro y Login Seguro");
        System.out.println("=".repeat(70));
        
        while (true) {
            System.out.println("\n=== SISTEMA DE AUTENTICACIÓN ===");
            System.out.println("1. Registrar usuario");
            System.out.println("2. Iniciar sesión");
            System.out.println("3. Verificar token de sesión");
            System.out.println("4. Ver estadísticas");
            System.out.println("0. Salir");
            System.out.print("\nOpción: ");
            
            String opcion = scanner.nextLine().trim();
            
            switch (opcion) {
                case "1":
                    registrarUsuario(scanner);
                    break;
                    
                case "2":
                    iniciarSesion(scanner);
                    break;
                    
                case "3":
                    verificarSesion(scanner);
                    break;
                    
                case "4":
                    mostrarEstadisticas();
                    break;
                    
                case "0":
                    System.out.println("\n¡Hasta pronto!");
                    scanner.close();
                    return;
                    
                default:
                    System.out.println("Opción no válida");
            }
        }
    }
}
