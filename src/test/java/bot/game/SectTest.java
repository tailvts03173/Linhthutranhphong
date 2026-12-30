package bot.game;

import org.junit.jupiter.api.Test;

import java.text.Normalizer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SectTest {
    @Test
    void nhanRaTenRoleDuGoDauKhacNhau() {
        assertTrue(Sect.HUYEN_HOA.matchesRoleName("huyền hoả"));
        assertTrue(Sect.THANH_VAN.matchesRoleName(Normalizer.normalize("Thanh Vân", Normalizer.Form.NFD)));
        assertFalse(Sect.THANH_VAN.matchesRoleName("Huyền Hỏa"));
    }
}
