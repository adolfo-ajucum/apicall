package org.example;
import javax.net.ssl.*;
import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.io.FileInputStream;
import java.security.*;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.Duration;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    // ⚠️ SOLO PARA DESARROLLO - NO USAR EN PRODUCCIÓN
    private static final boolean DEVELOPMENT_MODE = true;

    public static void callApi() throws IOException, InterruptedException,
            KeyStoreException, NoSuchAlgorithmException, CertificateException,
            UnrecoverableKeyException, KeyManagementException {

        // 🔹 Validar y obtener variables de entorno
        String apiUrl = getRequiredConfig("API_URL");
        String apiKey = getRequiredConfig("API_KEY");
        String p12Path = getRequiredConfig("P12_PATH");
        String p12Password = getRequiredConfig("P12_PASSWORD");

        System.out.println("🔗 Conectando a: " + apiUrl);
        if (DEVELOPMENT_MODE) {
            System.out.println("⚠️  MODO DESARROLLO: Validación SSL deshabilitada");
        }

        // 🔹 Cargar el certificado .p12
        KeyStore keyStore = loadP12Certificate(p12Path, p12Password);

        // 🔹 Configurar mTLS
        SSLContext sslContext = createSSLContext(keyStore, p12Password);

        // 🔹 Crear HttpClient con configuración optimizada
        HttpClient client = HttpClient.newBuilder()
                .sslContext(sslContext)
                .connectTimeout(Duration.ofSeconds(30))
                .build();

        // 🔹 Construir la petición
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("x-api-key", apiKey)
                .header("User-Agent", "MSPAS-FHIR-Client/1.0")
                .timeout(Duration.ofSeconds(60))
                .GET()
                .build();

        // 🔹 Ejecutar petición
        System.out.println("📤 Enviando petición...");
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // 🔹 Mostrar resultados
        System.out.println("📊 Código de estado: " + response.statusCode());
        System.out.println("📋 Headers de respuesta:");
        response.headers().map().forEach((key, value) ->
                System.out.println("  " + key + ": " + String.join(", ", value)));

        if (response.statusCode() == 200) {
            System.out.println("✅ Respuesta exitosa:");
            System.out.println(response.body());
        } else {
            System.out.println("❌ Error en la petición:");
            System.out.println(response.body());
        }
    }

    private static String getRequiredConfig(String key) {
        String value = config.get(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Variable de entorno requerida no encontrada: " + key);
        }
        return value.trim();
    }

    private static KeyStore loadP12Certificate(String p12Path, String p12Password)
            throws KeyStoreException, IOException, NoSuchAlgorithmException, CertificateException {

        System.out.println("🔐 Cargando certificado: " + p12Path);

        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (FileInputStream fis = new FileInputStream(p12Path)) {
            keyStore.load(fis, p12Password.toCharArray());
        }

        System.out.println("✅ Certificado cargado exitosamente");
        return keyStore;
    }

    private static SSLContext createSSLContext(KeyStore keyStore, String password)
            throws NoSuchAlgorithmException, KeyStoreException, UnrecoverableKeyException, KeyManagementException {

        // 🔑 Configurar KeyManager (certificado cliente para mTLS)
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(keyStore, password.toCharArray());

        TrustManager[] trustManagers;

        if (DEVELOPMENT_MODE) {
            // ⚠️ MODO DESARROLLO: Aceptar todos los certificados
            trustManagers = new TrustManager[] {
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() {
                            return null;
                        }
                        public void checkClientTrusted(X509Certificate[] certs, String authType) {
                            // No validar certificados del cliente
                        }
                        public void checkServerTrusted(X509Certificate[] certs, String authType) {
                            // No validar certificados del servidor
                            System.out.println("🔓 Certificado del servidor aceptado sin validación");
                        }
                    }
            };
        } else {
            // Modo producción: validar certificados normalmente
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init((KeyStore) null); // usar certificados del sistema
            trustManagers = tmf.getTrustManagers();
        }

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(kmf.getKeyManagers(), trustManagers, new SecureRandom());

        System.out.println("🔒 SSL Context configurado para mTLS");
        return sslContext;
    }

    // Método principal para pruebas
    public static void main(String[] args) {
        try {
            callApi();
        } catch (Exception e) {
            System.err.println("❌ Error al llamar la API:");
            e.printStackTrace();
        }
    }
}