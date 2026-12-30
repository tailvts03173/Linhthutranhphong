package bot.game;

import java.util.Optional;

/** Nơi lưu nhân vật. Phần SQL nằm trong bot.data. */
public interface PlayerStore {

    Optional<Player> find(long discordId);

    /** Tạo nhân vật nếu chưa có. Trả về false nếu đã có, và không thay đổi gì. */
    boolean createIfAbsent(long discordId, Sect sect);
}
