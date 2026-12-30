package bot.discord;

import bot.game.Sect;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JoinButtonTest {
    @Test
    void docLaiDuocMaNut() {
        JoinButton button = new JoinButton(123L, Sect.HUYEN_HOA);

        assertEquals(Optional.of(button), JoinButton.parse(button.id()));
    }

    @Test
    void boQuaMaLa() {
        assertEquals(Optional.empty(), JoinButton.parse("khac:1:THANH_VAN"));
        assertEquals(Optional.empty(), JoinButton.parse("nhapmon:abc:THANH_VAN"));
        assertEquals(Optional.empty(), JoinButton.parse("nhapmon:1:KHONG_CO"));
    }
}
