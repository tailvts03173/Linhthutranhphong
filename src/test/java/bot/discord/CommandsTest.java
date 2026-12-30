package bot.discord;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandsTest {
    @Test
    void layDuocTenLenh() {
        assertEquals(Optional.of("ping"), Commands.parse(".ping"));
        assertEquals(Optional.of("ping"), Commands.parse(".Ping abc"));
    }

    @Test
    void boQuaTinNhanThuong() {
        assertEquals(Optional.empty(), Commands.parse("ping"));
        assertEquals(Optional.empty(), Commands.parse("."));
        assertEquals(Optional.empty(), Commands.parse("..."));
        assertEquals(Optional.empty(), Commands.parse(". ping"));
    }
}
