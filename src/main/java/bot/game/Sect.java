package bot.game;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/** Tông môn. Tên hằng được lưu trong database nên không đổi. */
public enum Sect {
    THANH_VAN("Thanh Vân", List.of()),
    HUYEN_HOA("Huyền Hỏa", List.of("Huyền Hoả"));

    private final String displayName;
    private final List<String> otherSpellings;

    Sect(String displayName, List<String> otherSpellings) {
        this.displayName = displayName;
        this.otherSpellings = otherSpellings;
    }

    public String displayName() {
        return displayName;
    }

    /** Tên role có khớp tông này không, bỏ qua hoa thường và cách gõ dấu. */
    public boolean matchesRoleName(String roleName) {
        String wanted = normalize(roleName);
        return wanted.equals(normalize(displayName))
                || otherSpellings.stream().anyMatch(other -> wanted.equals(normalize(other)));
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text.strip(), Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
    }
}
