package bot.discord;

import bot.data.Database;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public final class CommandListener extends ListenerAdapter {
    private final Database database;
    private final CharacterCommands characters;

    public CommandListener(Database database) {
        this.database = database;
        this.characters = new CharacterCommands(database.players());
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (!event.isFromGuild() || event.getAuthor().isBot()) {
            return;
        }
        Commands.parse(event.getMessage().getContentRaw()).ifPresent(command -> {
            switch (command) {
                case "ping" -> ping(event);
                case "nhapmon" -> characters.join(event);
                case "hoso" -> characters.profile(event);
                default -> {
                    // Lệnh không biết thì bỏ qua
                }
            }
        });
    }

    @Override
    public void onButtonInteraction(ButtonInteractionEvent event) {
        JoinButton.parse(event.getComponentId())
                .ifPresent(button -> characters.onButton(event, button));
    }

    private void ping(MessageReceivedEvent event) {
        String status = database.isAlive() ? "hoạt động" : "lỗi";
        event.getChannel().sendMessage("Pong! Database: " + status).queue();
    }
}
