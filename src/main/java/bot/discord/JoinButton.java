package bot.discord;

import bot.game.Sect;

import java.util.Optional;

/** Mã của nút chọn tông: ghi cả người được phép bấm. */
record JoinButton(long userId, Sect sect) {
    private static final String PREFIX = "nhapmon";

    String id() {
        return PREFIX + ":" + userId + ":" + sect.name();
    }

    static Optional<JoinButton> parse(String id) {
        String[] parts = id.split(":");
        if (parts.length != 3 || !parts[0].equals(PREFIX)) {
            return Optional.empty();
        }
        try {
            return Optional.of(new JoinButton(Long.parseLong(parts[1]), Sect.valueOf(parts[2])));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
