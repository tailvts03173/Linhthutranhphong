package bot.data;

import bot.game.Player;
import bot.game.PlayerStore;
import bot.game.Sect;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Optional;

public final class PlayerRepository implements PlayerStore {
    private final DataSource dataSource;

    PlayerRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Player> find(long discordId) {
        String sql = """
                SELECT sect_code, realm, exp, spirit_stones, created_at
                FROM players WHERE discord_id = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, discordId);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Player(
                        discordId,
                        Sect.valueOf(row.getString("sect_code")),
                        row.getInt("realm"),
                        row.getLong("exp"),
                        row.getLong("spirit_stones"),
                        row.getObject("created_at", OffsetDateTime.class).toInstant()));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Không đọc được nhân vật", e);
        }
    }

    @Override
    public boolean createIfAbsent(long discordId, Sect sect) {
        // Khóa chính chặn việc tạo hai nhân vật, kể cả khi bấm nút hai lần cùng lúc
        String sql = """
                INSERT INTO players (discord_id, sect_code) VALUES (?, ?)
                ON CONFLICT (discord_id) DO NOTHING
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, discordId);
            statement.setString(2, sect.name());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Không tạo được nhân vật", e);
        }
    }
}
