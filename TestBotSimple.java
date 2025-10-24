import com.mycompany.chatbottelegram.bot.TelegramBot;

public class TestBotSimple {
    public static void main(String[] args) {
        // Test bot credentials - replace with your actual bot token and username
        String botToken = "YOUR_BOT_TOKEN_HERE";
        String botUsername = "YOUR_BOT_USERNAME_HERE";
        
        System.out.println("Starting Telegram Bot Test...");
        System.out.println("Bot Username: " + botUsername);
        System.out.println("Bot Token: " + (botToken.length() > 10 ? botToken.substring(0, 10) + "..." : botToken));
        
        try {
            TelegramBot bot = new TelegramBot(botUsername, botToken);
            System.out.println("Bot created successfully!");
            System.out.println("Bot is ready to receive messages...");
            System.out.println("Press Ctrl+C to stop the bot");
            
            // Start the bot
            bot.startReceiving();
            
        } catch (Exception e) {
            System.err.println("Error starting bot: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 