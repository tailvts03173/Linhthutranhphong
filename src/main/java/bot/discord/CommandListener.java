package bot.discord;

import bot.data.Database;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public final class CommandListener extends ListenerAdapter {
    private final Database database;

    public CommandListener(Database database) {
        this.database = database;
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (!event.isFromGuild() || event.getAuthor().isBot()) {
            return;
        }
        Commands.parse(event.getMessage().getContentRaw()).ifPresent(command -> {
            if (command.equals("ping")) {
                String status = database.isAlive() ? "hoạt động" : "lỗi";
                event.getChannel().sendMessage("Pong! Database: " + status).queue();
            }
        });
    }
}
