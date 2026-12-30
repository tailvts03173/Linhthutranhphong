package bot.discord;

import java.util.Locale;
import java.util.Optional;

/** Tách tên lệnh khỏi tin nhắn. Không phụ thuộc Discord nên test được. */
public final class Commands {
    private static final String PREFIX = ".";

    private Commands() {
    }

    /** ".Ping abc" thành "ping". Trả về rỗng nếu tin nhắn không phải lệnh. */
    public static Optional<String> parse(String message) {
        if (!message.startsWith(PREFIX)) {
            return Optional.empty();
        }
        String name = message.substring(PREFIX.length()).split("\\s", 2)[0];
        if (name.isEmpty() || !name.chars().allMatch(Character::isLetter)) {
            return Optional.empty();
        }
        return Optional.of(name.toLowerCase(Locale.ROOT));
    }
}
