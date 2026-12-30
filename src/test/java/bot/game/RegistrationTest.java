package bot.game;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationTest {

    /** Kho giả trong bộ nhớ, để test luật mà không cần database. */
    private static final class MemoryStore implements PlayerStore {
        private final Map<Long, Player> players = new HashMap<>();

        @Override
        public Optional<Player> find(long discordId) {
            return Optional.ofNullable(players.get(discordId));
        }

        @Override
        public boolean createIfAbsent(long discordId, Sect sect) {
            return players.putIfAbsent(discordId,
                    new Player(discordId, sect, 1, 0, 0, Instant.EPOCH)) == null;
        }
    }

    @Test
    void bamHaiLanChiTaoMotNhanVatVaKhongDoiTong() {
        Registration registration = new Registration(new MemoryStore());

        Registration.Result first = registration.join(1L, Sect.THANH_VAN);
        Registration.Result second = registration.join(1L, Sect.HUYEN_HOA);

        assertTrue(first.created());
        assertFalse(second.created());
        assertEquals(Sect.THANH_VAN, second.player().sect());
    }
}
