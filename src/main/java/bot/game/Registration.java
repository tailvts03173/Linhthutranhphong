package bot.game;

/** Luật nhập môn: mỗi người một nhân vật, đã chọn tông thì không đổi. */
public final class Registration {
    private final PlayerStore players;

    public Registration(PlayerStore players) {
        this.players = players;
    }

    public record Result(Player player, boolean created) {
    }

    public Result join(long discordId, Sect sect) {
        boolean created = players.createIfAbsent(discordId, sect);
        Player player = players.find(discordId)
                .orElseThrow(() -> new IllegalStateException("Không đọc được nhân vật vừa tạo"));
        return new Result(player, created);
    }
}
