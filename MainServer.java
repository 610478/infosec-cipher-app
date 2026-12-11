import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class MainServer {
    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", exchange -> {
            byte[] response = Files.readAllBytes(Paths.get("index.html"));
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        });

        server.createContext("/api/cipher", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> params = parseForm(body);

                String algo = params.get("algo");
                String mode = params.get("mode");
                String text = params.get("text");
                String key = params.get("key");

                String result;
                int status = 200;
                try {
                    boolean isEnc = "encrypt".equals(mode);
                    switch (algo) {
                        case "adfgvx":
                            result = isEnc ? ADFGVXCipher.encrypt(text, key) : ADFGVXCipher.decrypt(text, key);
                            break;
                        case "hill":
                            result = isEnc ? HillCipher.encrypt(text, key) : HillCipher.decrypt(text, key);
                            break;
                        case "xor":
                            result = isEnc ? RepeatingKeyXOR.encrypt(text, key) : RepeatingKeyXOR.decrypt(text, key);
                            break;
                        case "caesar":
                            int shift = Integer.parseInt(key.trim());
                            result = isEnc ? GeneralShiftCipher.encrypt(text, shift) : GeneralShiftCipher.decrypt(text, shift);
                            break;
                        case "playfair":
                            result = isEnc ? ExtendedPlayfairCipher.encrypt(text, key) : ExtendedPlayfairCipher.decrypt(text, key);
                            break;
                        default:
                            throw new IllegalArgumentException("Unknown algorithm");
                    }
                } catch (Exception e) {
                    status = 400;
                    result = "Error: " + e.getMessage();
                }

                byte[] resBytes = result.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
                exchange.sendResponseHeaders(status, resBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(resBytes);
                }
            }
        });

        server.start();
        System.out.println("Server running on port " + port);
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }
}