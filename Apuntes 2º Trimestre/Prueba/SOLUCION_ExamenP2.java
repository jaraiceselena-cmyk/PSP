import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;

/**
 * EXAMEN PRÁCTICO - PREGUNTA 2 (4 PUNTOS)
 * API de Clima con Autenticación y Cifrado
 * 
 * DEPENDENCIA MAVEN:
 * <dependency>
 *   <groupId>com.fasterxml.jackson.core</groupId>
 *   <artifactId>jackson-databind</artifactId>
 *   <version>2.15.2</version>
 * </dependency>
 * 
 * NOTA: Se usa OpenWeatherMap API como ejemplo
 * Registrarse en: https://openweathermap.org/api
 * 
 * AUTOR: [Nombre del alumno]
 * FECHA: [Fecha del examen]
 */
public class ExamenP2_APIClimaSegura {
    
    // Clave maestra AES (en producción, NO hardcodear)
    private static final byte[] MASTER_KEY = {
        0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08,
        0x09, 0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16
    };
    
    private static final String API_KEY_FILE = "encrypted_api_key.dat";
    private static final int MAX_HISTORY = 5;
    
    private static String apiKey = null;
    private static final List<WeatherHistoryEntry> history = new ArrayList<>();
    
    // ==================== CLASES DE MODELO ====================
    
    /**
     * Datos del clima
     */
    static class WeatherData {
        String city;
        double temperature;
        double feelsLike;
        String description;
        int humidity;
        double windSpeed;
        long timestamp;
        
        public WeatherData(String city, double temperature, double feelsLike,
                          String description, int humidity, double windSpeed) {
            this.city = city;
            this.temperature = temperature;
            this.feelsLike = feelsLike;
            this.description = description;
            this.humidity = humidity;
            this.windSpeed = windSpeed;
            this.timestamp = System.currentTimeMillis();
        }
        
        @Override
        public String toString() {
            return String.format("City:%s,Temp:%.1f,Feels:%.1f,Desc:%s,Hum:%d,Wind:%.1f",
                city, temperature, feelsLike, description, humidity, windSpeed);
        }
    }
    
    /**
     * Entrada del historial con hash
     */
    static class WeatherHistoryEntry {
        String city;
        long timestamp;
        String dataHash;
        WeatherData data;
        
        public WeatherHistoryEntry(WeatherData data) {
            this.city = data.city;
            this.timestamp = data.timestamp;
            this.data = data;
            this.dataHash = calculateHash(data.toString());
        }
        
        public boolean verifyIntegrity() {
            String currentHash = calculateHash(data.toString());
            return currentHash.equals(dataHash);
        }
        
        private String calculateHash(String input) {
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
                return Base64.getEncoder().encodeToString(hashBytes);
            } catch (Exception e) {
                throw new RuntimeException("Error calculando hash", e);
            }
        }
    }
    
    // ==================== CIFRADO AES ====================
    
    /**
     * Genera un IV aleatorio
     */
    static byte[] generateIV() {
        byte[] iv = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        return iv;
    }
    
    /**
     * Cifra datos con AES
     */
    static byte[] encrypt(String plainText, byte[] key, byte[] iv) {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            return cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new RuntimeException("Error cifrando", e);
        }
    }
    
    /**
     * Descifra datos con AES
     */
    static String decrypt(byte[] cipherBytes, byte[] key, byte[] iv) {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            byte[] plainBytes = cipher.doFinal(cipherBytes);
            return new String(plainBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Error descifrando", e);
        }
    }
    
    // ==================== GESTIÓN DE API KEY ====================
    
    /**
     * Guarda la API Key cifrada en archivo
     */
    static void saveApiKey(String apiKey) {
        try {
            // Generar IV aleatorio
            byte[] iv = generateIV();
            
            // Cifrar API Key
            byte[] encrypted = encrypt(apiKey, MASTER_KEY, iv);
            
            // Guardar: IV + datos cifrados
            FileOutputStream fos = new FileOutputStream(API_KEY_FILE);
            fos.write(iv);
            fos.write(encrypted);
            fos.close();
            
        } catch (IOException e) {
            throw new RuntimeException("Error guardando API Key", e);
        }
    }
    
    /**
     * Carga y descifra la API Key desde archivo
     */
    static String loadApiKey() {
        try {
            File file = new File(API_KEY_FILE);
            if (!file.exists()) {
                return null;
            }
            
            FileInputStream fis = new FileInputStream(file);
            
            // Leer IV (16 bytes)
            byte[] iv = new byte[16];
            fis.read(iv);
            
            // Leer datos cifrados
            byte[] encrypted = fis.readAllBytes();
            fis.close();
            
            // Descifrar
            return decrypt(encrypted, MASTER_KEY, iv);
            
        } catch (IOException e) {
            throw new RuntimeException("Error cargando API Key", e);
        }
    }
    
    /**
     * Configura la API Key
     */
    static void configurarApiKey(Scanner scanner) {
        System.out.println("\n=== CONFIGURAR API KEY ===\n");
        System.out.print("Introduce tu API Key: ");
        String key = scanner.nextLine().trim();
        
        if (key.isEmpty()) {
            System.out.println("✗ API Key vacía");
            return;
        }
        
        apiKey = key;
        saveApiKey(key);
        
        System.out.println("✓ API Key cifrada y guardada correctamente");
    }
    
    // ==================== CONSULTA DE CLIMA ====================
    
    /**
     * Consulta el clima de una ciudad usando OpenWeatherMap API
     */
    static WeatherData consultarClima(String city) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("API Key no configurada");
        }
        
        try {
            // Construir URL
            String url = String.format(
                "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric&lang=es",
                city.replace(" ", "%20"),
                apiKey
            );
            
            // Realizar petición
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
            
            HttpResponse<String> response = client.send(request, 
                HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() != 200) {
                throw new RuntimeException("Error HTTP: " + response.statusCode() + 
                    " - Verifica la API Key y el nombre de la ciudad");
            }
            
            // Parsear JSON
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.body());
            
            // Extraer datos
            String cityName = root.path("name").asText();
            double temp = root.path("main").path("temp").asDouble();
            double feelsLike = root.path("main").path("feels_like").asDouble();
            String description = root.path("weather").get(0).path("description").asText();
            int humidity = root.path("main").path("humidity").asInt();
            double windSpeed = root.path("wind").path("speed").asDouble();
            
            return new WeatherData(cityName, temp, feelsLike, description, humidity, windSpeed);
            
        } catch (Exception e) {
            throw new RuntimeException("Error consultando clima: " + e.getMessage(), e);
        }
    }
    
    /**
     * Realiza una consulta de clima interactiva
     */
    static void consultarClimaInteractivo(Scanner scanner) {
        System.out.println("\n=== CONSULTAR CLIMA ===\n");
        
        if (apiKey == null || apiKey.isEmpty()) {
            System.out.println("✗ Error: Primero debes configurar la API Key");
            return;
        }
        
        System.out.print("Ciudad: ");
        String city = scanner.nextLine().trim();
        
        if (city.isEmpty()) {
            System.out.println("✗ Ciudad vacía");
            return;
        }
        
        System.out.println("\nConsultando clima de " + city + "...");
        
        try {
            WeatherData data = consultarClima(city);
            
            System.out.println("✓ Datos obtenidos\n");
            System.out.println("CLIMA EN " + data.city.toUpperCase() + ":");
            System.out.printf("  Temperatura: %.1f°C%n", data.temperature);
            System.out.printf("  Sensación térmica: %.1f°C%n", data.feelsLike);
            System.out.println("  Descripción: " + data.description);
            System.out.println("  Humedad: " + data.humidity + "%");
            System.out.printf("  Viento: %.1f km/h%n", data.windSpeed);
            
            // Añadir al historial
            addToHistory(data);
            System.out.println("\n✓ Consulta guardada en historial");
            
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== HISTORIAL ====================
    
    /**
     * Añade una consulta al historial (máximo 5)
     */
    static void addToHistory(WeatherData data) {
        WeatherHistoryEntry entry = new WeatherHistoryEntry(data);
        history.add(0, entry); // Añadir al inicio
        
        // Mantener solo las últimas 5
        while (history.size() > MAX_HISTORY) {
            history.remove(history.size() - 1);
        }
    }
    
    /**
     * Muestra el historial con verificación de integridad
     */
    static void mostrarHistorial() {
        System.out.println("\n=== HISTORIAL DE CONSULTAS ===\n");
        
        if (history.isEmpty()) {
            System.out.println("No hay consultas en el historial");
            return;
        }
        
        for (int i = 0; i < history.size(); i++) {
            WeatherHistoryEntry entry = history.get(i);
            Date date = new Date(entry.timestamp);
            
            System.out.printf("%d. %s - %s%n", 
                i + 1,
                entry.city,
                date.toString()
            );
            
            System.out.println("   Hash: " + entry.dataHash.substring(0, 20) + "... " +
                (entry.verifyIntegrity() ? "✓ Integridad OK" : "✗ Datos modificados"));
            System.out.printf("   Temp: %.1f°C, Hum: %d%%%n%n",
                entry.data.temperature,
                entry.data.humidity
            );
        }
    }
    
    // ==================== PROGRAMA PRINCIPAL ====================
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=".repeat(70));
        System.out.println("EXAMEN PRÁCTICO - PREGUNTA 2");
        System.out.println("API de Clima con Autenticación y Cifrado");
        System.out.println("=".repeat(70));
        
        // Intentar cargar API Key guardada
        try {
            apiKey = loadApiKey();
            if (apiKey != null) {
                System.out.println("\n✓ API Key cargada desde archivo cifrado");
            }
        } catch (Exception e) {
            System.out.println("\n⚠️  No se pudo cargar API Key guardada");
        }
        
        while (true) {
            System.out.println("\n=== CONSULTA DE CLIMA ===");
            System.out.println("1. Consultar clima");
            System.out.println("2. Configurar API Key");
            System.out.println("3. Ver historial");
            System.out.println("4. Información");
            System.out.println("0. Salir");
            System.out.print("\nOpción: ");
            
            String opcion = scanner.nextLine().trim();
            
            switch (opcion) {
                case "1":
                    consultarClimaInteractivo(scanner);
                    break;
                    
                case "2":
                    configurarApiKey(scanner);
                    break;
                    
                case "3":
                    mostrarHistorial();
                    break;
                    
                case "4":
                    mostrarInformacion();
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
    
    static void mostrarInformacion() {
        System.out.println("\n=== INFORMACIÓN ===\n");
        System.out.println("OBTENER API KEY:");
        System.out.println("1. Regístrate en https://openweathermap.org/api");
        System.out.println("2. Verifica tu email");
        System.out.println("3. Ve a 'API keys' en tu cuenta");
        System.out.println("4. Copia la clave predeterminada");
        System.out.println("\nNOTA: La clave puede tardar unos minutos en activarse");
        
        System.out.println("\nSEGURIDAD:");
        System.out.println("- La API Key se almacena cifrada con AES-128");
        System.out.println("- Se usa un IV aleatorio para cada cifrado");
        System.out.println("- El historial verifica integridad con SHA-256");
    }
}
