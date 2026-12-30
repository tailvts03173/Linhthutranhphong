package bot.game;

import java.time.Instant;

public record Player(long discordId, Sect sect, int realm, long exp, long spiritStones, Instant createdAt) {

    public String realmName() {
        return "Luyện Khí tầng " + realm;
    }
}
