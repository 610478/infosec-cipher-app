import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class MainServer {
    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", exchange -> {
            try {
                Path htmlPath = Paths.get("index.html");
                if (!Files.exists(htmlPath)) {
                    sendResponse(exchange, 404, "text/plain; charset=UTF-8", "index.html not found");
                    return;
                }
                byte[] response = Files.readAllBytes(htmlPath);
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, response.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response);
                }
            } catch (Exception e) {
                sendResponse(exchange, 500, "text/plain; charset=UTF-8", "Server error: " + e.getMessage());
            }
        });

        server.createContext("/api/cipher", exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "text/plain; charset=UTF-8", "Method Not Allowed");
                return;
            }

            try {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> params = parseForm(body);

                String algo = params.getOrDefault("algo", "").trim().toLowerCase();
                String mode = params.getOrDefault("mode", "").trim().toLowerCase();
                String text = params.getOrDefault("text", "");
                String key = params.getOrDefault("key", "");

                boolean isEnc = "encrypt".equals(mode);
                String result;

                switch (algo) {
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

                sendResponse(exchange, 200, "text/plain; charset=UTF-8", result);
            } catch (Exception e) {
                sendResponse(exchange, 400, "text/plain; charset=UTF-8", "Error: " + e.getMessage());
            }
        });

        server.start();
        System.out.println("Server running on port " + port);
    }

    private static void sendResponse(com.sun.net.httpserver.HttpExchange exchange, int status, String contentType, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.isEmpty()) {
            return map;
        }
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(
                    URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(kv[1], StandardCharsets.UTF_8)
                );
            }
        }
        return map;
    }
}