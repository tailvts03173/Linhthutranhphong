package bot;

import bot.config.Config;
import bot.data.Database;
import bot.discord.CommandListener;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

import java.io.IOException;
import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        Config config = Config.load(Path.of(".env"), System.getenv());

        Database database = Database.open(config);
        Runtime.getRuntime().addShutdownHook(new Thread(database::close));

        JDABuilder.createLight(config.discordToken(),
                        GatewayIntent.GUILD_MESSAGES,
                        GatewayIntent.MESSAGE_CONTENT)
                .addEventListeners(new CommandListener(database))
                .build()
                .awaitReady();
    }
}
