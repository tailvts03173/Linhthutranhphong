package bot.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Cấu hình đọc từ file .env. Biến môi trường (dùng trên Render) được ưu tiên hơn. */
public record Config(String discordToken, String dbUrl, String dbUser, String dbPassword) {

    public static Config load(Path envFile, Map<String, String> environment) throws IOException {
        Map<String, String> values = new HashMap<>();
        if (Files.exists(envFile)) {
            values.putAll(parse(Files.readString(envFile, StandardCharsets.UTF_8)));
        }
        values.putAll(environment);
        return new Config(
                require(values, "DISCORD_TOKEN"),
                require(values, "DB_URL"),
                require(values, "DB_USER"),
                require(values, "DB_PASSWORD"));
    }

    static Map<String, String> parse(String content) {
        Map<String, String> values = new HashMap<>();
        // Bỏ ký tự BOM mà một số trình soạn thảo trên Windows thêm vào đầu file
        String text = content.startsWith("\uFEFF") ? content.substring(1) : content;
        text.lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .forEach(line -> {
                    int equals = line.indexOf('=');
                    if (equals > 0) {
                        values.put(line.substring(0, equals).strip(),
                                unquote(line.substring(equals + 1).strip()));
                    }
                });
        return values;
    }

    private static String unquote(String value) {
        boolean quoted = value.length() >= 2
                && (value.startsWith("\"") && value.endsWith("\"")
                || value.startsWith("'") && value.endsWith("'"));
        return quoted ? value.substring(1, value.length() - 1) : value;
    }

    private static String require(Map<String, String> values, String key) {
        String value = values.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Thiếu " + key + " trong file .env");
        }
        return value;
    }

    /** Không để lộ token và mật khẩu khi lỡ in cấu hình ra log. */
    @Override
    public String toString() {
        return "Config[dbUrl=" + dbUrl + ", dbUser=" + dbUser + "]";
    }
}
