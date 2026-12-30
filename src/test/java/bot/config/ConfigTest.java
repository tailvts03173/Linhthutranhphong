package bot.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConfigTest {
    private static final String FULL = """
            # ghi chú
            DISCORD_TOKEN=abc
            DB_URL=jdbc:postgresql://localhost:5432/tutien
            DB_USER="tutien"
            DB_PASSWORD=a=b
            """;

    @TempDir
    Path dir;

    @Test
    void docDuocFileEnv() throws IOException {
        Path file = Files.writeString(dir.resolve(".env"), "\uFEFF" + FULL);

        Config config = Config.load(file, Map.of());

        assertEquals("abc", config.discordToken());
        assertEquals("tutien", config.dbUser());
        assertEquals("a=b", config.dbPassword());
    }

    @Test
    void bienMoiTruongDuocUuTien() throws IOException {
        Path file = Files.writeString(dir.resolve(".env"), FULL);

        Config config = Config.load(file, Map.of("DISCORD_TOKEN", "xyz"));

        assertEquals("xyz", config.discordToken());
    }

    @Test
    void thieuGiaTriThiBaoLoi() {
        assertThrows(IllegalStateException.class,
                () -> Config.load(dir.resolve("khong-co"), Map.of()));
    }

    @Test
    void khongInRaTokenVaMatKhau() {
        Config config = new Config("token-bi-mat", "url", "user", "mat-khau");

        assertFalse(config.toString().contains("token-bi-mat"));
        assertFalse(config.toString().contains("mat-khau"));
    }
}
