package bot.discord;

import bot.game.Player;
import bot.game.PlayerStore;
import bot.game.Registration;
import bot.game.Sect;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Lệnh .nhapmon và .hoso. */
final class CharacterCommands {
    private static final Logger LOG = LoggerFactory.getLogger(CharacterCommands.class);
    private static final String ERROR = "Có lỗi khi truy cập dữ liệu, bạn thử lại sau.";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            .withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    private final PlayerStore players;
    private final Registration registration;

    CharacterCommands(PlayerStore players) {
        this.players = players;
        this.registration = new Registration(players);
    }

    void join(MessageReceivedEvent event) {
        Member member = event.getMember();
        if (member == null) {
            return;
        }
        Consumer<String> reply = text -> event.getChannel().sendMessage(text).queue();
        try {
            Optional<Player> existing = players.find(member.getIdLong());
            if (existing.isPresent()) {
                // Gõ lại .nhapmon để được gán lại role nếu lần trước gán lỗi
                Sect sect = existing.get().sect();
                grantRole(event.getGuild(), member, sect,
                        note -> reply.accept("Bạn đã là đệ tử " + sect.displayName() + ". " + note));
                return;
            }
        } catch (RuntimeException e) {
            LOG.error("Lỗi .nhapmon", e);
            reply.accept(ERROR);
            return;
        }
        event.getChannel()
                .sendMessage(member.getAsMention() + " chọn tông môn (đã chọn thì không đổi được):")
                .setComponents(ActionRow.of(
                        button(member, Sect.THANH_VAN),
                        button(member, Sect.HUYEN_HOA)))
                .queue();
    }

    private static Button button(Member member, Sect sect) {
        return Button.primary(new JoinButton(member.getIdLong(), sect).id(), sect.displayName());
    }

    void onButton(ButtonInteractionEvent event, JoinButton button) {
        Member member = event.getMember();
        Guild guild = event.getGuild();
        if (member == null || guild == null) {
            return;
        }
        if (member.getIdLong() != button.userId()) {
            event.reply("Nút này của người khác. Gõ .nhapmon để tạo nhân vật của bạn.")
                    .setEphemeral(true)
                    .queue();
            return;
        }
        // Báo cho Discord đã nhận trước khi gọi database, vì chỉ có 3 giây để trả lời
        event.deferEdit().queue();
        Consumer<String> edit = text -> event.getHook()
                .editOriginal(text)
                .setComponents(List.of())
                .queue();
        try {
            Registration.Result result = registration.join(member.getIdLong(), button.sect());
            Sect sect = result.player().sect();
            String start = result.created()
                    ? member.getAsMention() + " đã bái nhập " + sect.displayName() + "! "
                    : "Bạn đã là đệ tử " + sect.displayName() + ". ";
            grantRole(guild, member, sect, note -> edit.accept(start + note));
        } catch (RuntimeException e) {
            LOG.error("Lỗi chọn tông môn", e);
            edit.accept(ERROR);
        }
    }

    /** Gán role tông môn rồi đưa câu thông báo cho done. */
    private void grantRole(Guild guild, Member member, Sect sect, Consumer<String> done) {
        Optional<Role> role = guild.getRoles().stream()
                .filter(candidate -> sect.matchesRoleName(candidate.getName()))
                .findFirst();
        if (role.isEmpty()) {
            done.accept("Server chưa có role \"" + sect.displayName()
                    + "\". Tạo role xong hãy gõ .nhapmon lại.");
            return;
        }
        if (!guild.getSelfMember().hasPermission(Permission.MANAGE_ROLES)
                || !guild.getSelfMember().canInteract(role.get())) {
            done.accept("Bot chưa gán được role. Cấp quyền Quản Lý Vai Trò và kéo role của bot "
                    + "lên trên role tông môn, rồi gõ .nhapmon lại.");
            return;
        }
        guild.addRoleToMember(member, role.get()).queue(
                ignored -> done.accept("Đã gán role. Gõ .hoso để xem nhân vật."),
                error -> {
                    LOG.warn("Không gán được role", error);
                    done.accept("Chưa gán được role, bạn gõ .nhapmon lại sau.");
                });
    }

    void profile(MessageReceivedEvent event) {
        Member member = event.getMember();
        if (member == null) {
            return;
        }
        try {
            Optional<Player> found = players.find(member.getIdLong());
            if (found.isEmpty()) {
                event.getChannel().sendMessage("Bạn chưa nhập môn. Gõ .nhapmon để bắt đầu.").queue();
                return;
            }
            Player player = found.get();
            EmbedBuilder embed = new EmbedBuilder()
                    .setTitle("Hồ sơ của " + member.getEffectiveName())
                    .addField("Tông môn", player.sect().displayName(), true)
                    .addField("Cảnh giới", player.realmName(), true)
                    .addField("Kinh nghiệm", String.valueOf(player.exp()), true)
                    .addField("Linh thạch", String.valueOf(player.spiritStones()), true)
                    .addField("Nhập môn", DATE.format(player.createdAt()), true);
            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        } catch (RuntimeException e) {
            LOG.error("Lỗi .hoso", e);
            event.getChannel().sendMessage(ERROR).queue();
        }
    }
}
