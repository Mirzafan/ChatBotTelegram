import com.mycompany.chatbottelegram.bot.TelegramBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class TestContactDebug {
    public static void main(String[] args) {
        // Test bot credentials - replace with your actual bot token and username
        String botToken = "7728158540:AAEkDVzKVTvuqbUgu_LRU6Ip6oa8AvNuIOo";
        String botUsername = "Pbo15080bot";
        
        System.out.println("=== CONTACT DEBUG TEST ===");
        System.out.println("Bot Username: " + botUsername);
        System.out.println("Bot Token: " + (botToken.length() > 10 ? botToken.substring(0, 10) + "..." : botToken));
        System.out.println();
        
        try {
            // Create bot instance
            TelegramBot bot = new TelegramBot(botUsername, botToken);
            System.out.println("✅ Bot instance created successfully!");
            
            // Test bot connection
            System.out.println("Testing bot connection...");
            String botName = bot.getMe().getFirstName();
            System.out.println("✅ Bot connection successful!");
            System.out.println("Bot name: " + botName);
            System.out.println("Bot username: " + bot.getMe().getUserName());
            System.out.println("Bot ID: " + bot.getMe().getId());
            
            // Register bot
            System.out.println();
            System.out.println("Registering bot...");
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(bot);
            
            System.out.println("✅ Bot registered successfully!");
            System.out.println();
            System.out.println("=== DEBUG INSTRUCTIONS ===");
            System.out.println("1. Open Telegram and search for @" + botUsername);
            System.out.println("2. Send any message to the bot");
            System.out.println("3. Bot should send a welcome message with contact button");
            System.out.println("4. Press the contact button");
            System.out.println("5. Check the console output for detailed logs");
            System.out.println();
            System.out.println("Bot is now listening for messages...");
            System.out.println("Press Ctrl+C to stop the bot");
            
            // Keep the application running
            Thread.sleep(Long.MAX_VALUE);
            
        } catch (TelegramApiException e) {
            System.err.println("❌ Telegram API Error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 