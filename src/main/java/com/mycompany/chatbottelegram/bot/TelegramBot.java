package com.mycompany.chatbottelegram.bot;

import com.mycompany.chatbottelegram.dao.KeywordDAO;
import com.mycompany.chatbottelegram.dao.MemberDAO;
import com.mycompany.chatbottelegram.dao.MessageDAO;
import com.mycompany.chatbottelegram.entity.Keyword;
import com.mycompany.chatbottelegram.entity.Member;
import com.mycompany.chatbottelegram.entity.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardRemove;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.concurrent.ConcurrentHashMap;

public class TelegramBot extends TelegramLongPollingBot {
    
    private static final Logger logger = LoggerFactory.getLogger(TelegramBot.class);
    
    private final String botUsername;
    private final String botToken;
    private final MemberDAO memberDAO;
    private final KeywordDAO keywordDAO;
    private final MessageDAO messageDAO;
    
    // Map untuk menyimpan list keyword terakhir yang dikirim ke user
    private final Map<Long, List<Keyword>> userKeywordListMap = new ConcurrentHashMap<>();
    
    public TelegramBot(String botUsername, String botToken) {
        this.botUsername = botUsername;
        this.botToken = botToken;
        this.memberDAO = new MemberDAO();
        this.keywordDAO = new KeywordDAO();
        this.messageDAO = new MessageDAO();
    }
    
    @Override
    public String getBotUsername() {
        return botUsername;
    }
    
    @Override
    public String getBotToken() {
        return botToken;
    }
    
    @Override
    public void onUpdateReceived(Update update) {
        try {
            logger.info("Received update: {}", update.getUpdateId());
            
            if (update.hasMessage()) {
                org.telegram.telegrambots.meta.api.objects.Message message = update.getMessage();
                logger.info("Message received from {} (ID: {}) in chat {}", 
                           message.getFrom().getFirstName(), 
                           message.getFrom().getId(), 
                           message.getChatId());
                
                // Log message type for debugging
                if (message.hasText()) {
                    logger.info("Processing TEXT message: {}", message.getText());
                    handleTextMessage(update);
                } else if (message.hasContact()) {
                    logger.info("Processing CONTACT message from user: {}", message.getFrom().getFirstName());
                    logger.info("Contact details - Phone: {}, Name: {}", 
                               message.getContact().getPhoneNumber(),
                               message.getContact().getFirstName());
                    handleContactMessage(update);
                } else if (message.hasPhoto()) {
                    logger.info("Received PHOTO message - ignoring");
                    sendMessage(message.getChatId(), "Maaf, saya hanya dapat memproses pesan teks dan kontak.");
                } else if (message.hasDocument()) {
                    logger.info("Received DOCUMENT message - ignoring");
                    sendMessage(message.getChatId(), "Maaf, saya hanya dapat memproses pesan teks dan kontak.");
                } else if (message.hasSticker()) {
                    logger.info("Received STICKER message - ignoring");
                    sendMessage(message.getChatId(), "Maaf, saya hanya dapat memproses pesan teks dan kontak.");
                } else {
                    logger.info("Received other message type - ignoring");
                    sendMessage(message.getChatId(), "Maaf, saya hanya dapat memproses pesan teks dan kontak.");
                }
            } else {
                logger.info("Received non-message update - ignoring");
            }
        } catch (Exception e) {
            logger.error("Error handling update", e);
            // Try to send error message to user if possible
            try {
                if (update.hasMessage()) {
                    sendMessage(update.getMessage().getChatId(), 
                              "Maaf, terjadi kesalahan dalam memproses pesan Anda. Silakan coba lagi.");
                }
            } catch (Exception ex) {
                logger.error("Error sending error message to user", ex);
            }
        }
    }
    
    private void handleTextMessage(Update update) {
        org.telegram.telegrambots.meta.api.objects.Message telegramMessage = update.getMessage();
        User telegramUser = telegramMessage.getFrom();
        String text = telegramMessage.getText();
        Long chatId = telegramMessage.getChatId();
        Long messageId = telegramMessage.getMessageId().longValue();
        
        logger.info("Received message from {} ({}): {}", 
                   telegramUser.getFirstName(), telegramUser.getId(), text);
        
        // Save incoming message
        saveIncomingMessage(telegramUser, messageId, chatId, text);
        
        // Check if user is registered
        Optional<Member> memberOpt = memberDAO.findByTelegramId(telegramUser.getId().longValue());
        
        if (!memberOpt.isPresent()) {
            // New user - register them
            handleNewUser(telegramUser, chatId);
            return;
        }
        
        Member member = memberOpt.get();
        
        if (!member.isVerified()) {
            // Unverified user
            handleUnverifiedUser(member, chatId, text);
            return;
        }
        
        // Cek jika input berupa angka dan user sebelumnya menerima list keyword
        if (text.matches("\\d+") && userKeywordListMap.containsKey(chatId)) {
            int idx = Integer.parseInt(text) - 1;
            List<Keyword> lastKeywords = userKeywordListMap.get(chatId);
            if (idx >= 0 && idx < lastKeywords.size()) {
                Keyword selected = lastKeywords.get(idx);
                sendMessage(chatId, "Jawaban untuk keyword '" + selected.getKeyword() + "':\n\n" + selected.getResponse());
            } else {
                sendMessage(chatId, "Nomor keyword tidak valid. Silakan pilih nomor dari daftar yang tersedia.");
            }
            // Reset mapping setelah user memilih
            userKeywordListMap.remove(chatId);
            return;
        }
        
        // Verified user - process message
        handleVerifiedUser(member, chatId, text);
    }
    
    private void handleContactMessage(Update update) {
        try {
            org.telegram.telegrambots.meta.api.objects.Message telegramMessage = update.getMessage();
            User telegramUser = telegramMessage.getFrom();
            Long chatId = telegramMessage.getChatId();
            
            logger.info("Processing contact message from user {} (ID: {})", 
                       telegramUser.getFirstName(), telegramUser.getId());
            
            // Log contact details
            if (telegramMessage.getContact() != null) {
                logger.info("Contact received - Phone: {}, First Name: {}, Last Name: {}", 
                           telegramMessage.getContact().getPhoneNumber(),
                           telegramMessage.getContact().getFirstName(),
                           telegramMessage.getContact().getLastName());
            } else {
                logger.error("Contact object is null!");
                sendMessage(chatId, "❌ Error: Data kontak tidak valid. Silakan coba lagi.");
                return;
            }
            
            Optional<Member> memberOpt = memberDAO.findByTelegramId(telegramUser.getId().longValue());
            logger.info("Looking for member with Telegram ID: {}", telegramUser.getId());
            
            if (memberOpt.isPresent()) {
                Member member = memberOpt.get();
                logger.info("Found member: {} (Verified: {})", member.getFullName(), member.isVerified());
                
                if (!member.isVerified()) {
                    logger.info("Verifying member: {}", member.getFullName());
                    
                    // Update member with phone number and verify
                    member.setPhoneNumber(telegramMessage.getContact().getPhoneNumber());
                    member.setVerified(true);
                    
                    try {
                        memberDAO.update(member);
                        logger.info("Member verified successfully: {}", member.getFullName());
                        
                        // Send success message and remove keyboard
                        String successMessage = "✅ Akun Anda telah berhasil diverifikasi!\n\n" +
                                "📱 Nomor telepon: " + telegramMessage.getContact().getPhoneNumber() + "\n" +
                                "👤 Nama: " + telegramMessage.getContact().getFirstName() + "\n\n" +
                                "Sekarang Anda dapat menggunakan semua fitur bot.\n" +
                                "Ketik /help untuk melihat menu yang tersedia.";
                        
                        logger.info("Sending success message to chat: {}", chatId);
                        sendMessageWithRemoveKeyboard(chatId, successMessage);
                        
                        // Tambahkan notifikasi untuk meminta user /start ulang botnya
                        String notifRestart = "\uD83D\uDD04 Anda sudah terverifikasi, silakan /start ulang botnya untuk mulai menggunakan fitur.";
                        sendMessage(chatId, notifRestart);
                        
                    } catch (Exception e) {
                        logger.error("Error updating member in database", e);
                        sendMessage(chatId, "❌ Terjadi kesalahan saat menyimpan data. Silakan coba lagi.");
                    }
                } else {
                    logger.info("Member already verified: {}", member.getFullName());
                    sendMessage(chatId, "✅ Akun Anda sudah terverifikasi sebelumnya.");
                }
            } else {
                logger.warn("Member not found for Telegram ID: {}", telegramUser.getId());
                sendMessage(chatId, "❌ Terjadi kesalahan. Silakan coba lagi atau hubungi admin.");
            }
            
        } catch (Exception e) {
            logger.error("Error in handleContactMessage", e);
            try {
                Long chatId = update.getMessage().getChatId();
                sendMessage(chatId, "❌ Terjadi kesalahan dalam memproses kontak. Silakan coba lagi.");
            } catch (Exception ex) {
                logger.error("Error sending error message", ex);
            }
        }
    }
    
    private void handleNewUser(User telegramUser, Long chatId) {
        // Create new member
        Member newMember = new Member(
            telegramUser.getId().longValue(),
            telegramUser.getFirstName(),
            telegramUser.getLastName(),
            telegramUser.getUserName()
        );
        
        memberDAO.save(newMember);
        
        String welcomeMessage = "👋 Selamat datang di Bot Telegram!\n\n" +
                "Untuk menggunakan bot ini, Anda perlu mendaftar terlebih dahulu.\n\n" +
                "Silakan kirim nomor telepon Anda dengan menekan tombol di bawah ini:";
        
        sendMessageWithContactKeyboard(chatId, welcomeMessage);
    }
    
    private void handleUnverifiedUser(Member member, Long chatId, String text) {
        if (text.equals("/register") || text.equalsIgnoreCase("daftar")) {
            String registerMessage = "📱 Silakan kirim nomor telepon Anda untuk verifikasi.\n\n" +
                    "Gunakan tombol 'Kirim Kontak' di bawah ini:";
            sendMessageWithContactKeyboard(chatId, registerMessage);
        } else {
            String unverifiedMessage = "⚠️ Akun Anda belum terverifikasi.\n\n" +
                    "Silakan ketik /register untuk mendaftar dan verifikasi akun Anda.";
            sendMessage(chatId, unverifiedMessage);
        }
    }
    
    private void handleVerifiedUser(Member member, Long chatId, String text) {
        // Update last activity
        memberDAO.updateLastActivity(member.getTelegramId());
        
        // Handle commands
        if (text.startsWith("/")) {
            handleCommands(member, chatId, text);
            return;
        }
        
        // Check for keyword matches
        Optional<Keyword> keywordMatch = findKeywordMatch(text);
        if (keywordMatch.isPresent()) {
            Keyword keyword = keywordMatch.get();
            keyword.incrementUsageCount();
            keywordDAO.update(keyword);
            
            sendMessage(chatId, keyword.getResponse());
            return;
        }
        
        // Default response
        String defaultResponse = "Terima kasih atas pesan Anda!\n\n" +
                "Ketik /help untuk melihat menu yang tersedia.";
        sendMessage(chatId, defaultResponse);
    }
    
    private void handleCommands(Member member, Long chatId, String text) {
        switch (text.toLowerCase()) {
            case "/start":
                String startMessage = "🎉 Selamat datang kembali, " + member.getFirstName() + "!\n\n" +
                        "Bot ini siap membantu Anda. Berikut adalah daftar keyword yang tersedia:\n\n";
                
                
                startMessage += "Ketik /help untuk melihat menu lengkap yang tersedia.";
                sendMessage(chatId, startMessage);
                break;
                
            case "/help":
                String helpMessage = "📋 Menu Bantuan:\n\n" +
                        "/start - Memulai bot (dengan daftar keyword)\n" +
                        "/help - Menampilkan menu ini\n" +
                        "/profile - Lihat profil Anda\n" +
                        "/info - Informasi bot\n\n" +
                        "Atau ketik keyword di bawah ini.\n"+
                        "Ketik 1 untuk rekomendasi lagu indonesia.\n"+
                        "Ketik 2 untuk rekomendasi lagu inggris.\n"+
                        "Ketik 3 untuk rekomendasi lagu rock.\n"+
                        "Ketik 4 untuk rekomendasi lagu pop.\n"+
                        "Ketik 5 untuk rekomendasi lagu hiphop.";
                sendMessage(chatId, helpMessage);
                break;
                
            case "/profile":
                String profileMessage = "👤 Profil Anda:\n\n" +
                        "Nama: " + member.getFullName() + "\n" +
                        "Username: " + (member.getUsername() != null ? "@" + member.getUsername() : "Tidak ada") + "\n" +
                        "Status: " + (member.isVerified() ? "✅ Terverifikasi" : "❌ Belum terverifikasi") + "\n" +
                        "Bergabung: " + member.getCreatedAt().toLocalDate();
                sendMessage(chatId, profileMessage);
                break;
                
            case "/info":
                String infoMessage = "ℹ️ Informasi Bot:\n\n" +
                        "Bot ini dibuat untuk memberikan layanan otomatis.\n" +
                        "Fitur yang tersedia:\n" +
                        "• Respons otomatis berdasarkan keyword\n" +
                        "• Verifikasi member\n" +
                        "• Broadcast pesan\n" +
                        "• Dan banyak lagi...";
                sendMessage(chatId, infoMessage);
                break;
                
            default:
                String unknownCommand = "❓ Perintah tidak dikenal.\n\n" +
                        "Ketik /help untuk melihat menu yang tersedia.";
                sendMessage(chatId, unknownCommand);
                break;
        }
    }
    
    private Optional<Keyword> findKeywordMatch(String text) {
        List<Keyword> keywords = keywordDAO.findActiveKeywords();
        
        // Sort by priority (higher priority first)
        keywords.sort((k1, k2) -> Integer.compare(k2.getPriority(), k1.getPriority()));
        
        for (Keyword keyword : keywords) {
            if (keyword.isRegex()) {
                try {
                    Pattern pattern = Pattern.compile(keyword.getKeyword(), 
                        keyword.isCaseSensitive() ? 0 : Pattern.CASE_INSENSITIVE);
                    if (pattern.matcher(text).find()) {
                        return Optional.of(keyword);
                    }
                } catch (Exception e) {
                    logger.error("Error matching regex keyword: {}", keyword.getKeyword(), e);
                }
            } else {
                String searchText = keyword.isCaseSensitive() ? text : text.toLowerCase();
                String keywordText = keyword.isCaseSensitive() ? keyword.getKeyword() : keyword.getKeyword().toLowerCase();
                
                if (searchText.contains(keywordText)) {
                    return Optional.of(keyword);
                }
            }
        }
        
        return Optional.empty();
    }
    
    private void saveIncomingMessage(User telegramUser, Long messageId, Long chatId, String text) {
        try {
            Optional<Member> memberOpt = memberDAO.findByTelegramId(telegramUser.getId().longValue());
            Member member = memberOpt.orElse(null);
            
            Message message = new Message(
                messageId,
                chatId,
                member,
                Message.MessageType.TEXT,
                Message.Direction.INCOMING,
                text
            );
            
            messageDAO.save(message);
        } catch (Exception e) {
            logger.error("Error saving incoming message", e);
        }
    }
    
    public void sendMessage(Long chatId, String text) {
        try {
            logger.info("Attempting to send message to chat {}: {}", chatId, text.substring(0, Math.min(text.length(), 50)) + "...");
            
            SendMessage message = new SendMessage();
            message.setChatId(chatId.toString());
            message.setText(text);
            message.enableMarkdown(true);
            
            logger.info("Executing send message...");
            org.telegram.telegrambots.meta.api.objects.Message sentMessage = execute(message);
            
            logger.info("Message sent successfully! Message ID: {}", sentMessage.getMessageId());
            
            // Save outgoing message
            saveOutgoingMessage(chatId, sentMessage.getMessageId().longValue(), text);
            
            logger.info("Message sent to chat {}: {}", chatId, text);
        } catch (TelegramApiException e) {
            logger.error("Error sending message to chat {}: {}", chatId, e.getMessage());
            logger.error("Error details: {}", e.getLocalizedMessage());
            if (e.getCause() != null) {
                logger.error("Root cause: {}", e.getCause().getMessage());
            }
        } catch (Exception e) {
            logger.error("Unexpected error sending message to chat {}: {}", chatId, e.getMessage());
            logger.error("Error details: {}", e.getLocalizedMessage());
        }
    }
    
    private void saveOutgoingMessage(Long chatId, Long messageId, String text) {
        try {
            Message message = new Message(
                messageId,
                chatId,
                null, // Member will be null for outgoing messages
                Message.MessageType.TEXT,
                Message.Direction.OUTGOING,
                text
            );
            
            messageDAO.save(message);
        } catch (Exception e) {
            logger.error("Error saving outgoing message", e);
        }
    }
    
    public void broadcastMessage(String message, List<Member> recipients) {
        logger.info("Starting broadcast to {} recipients", recipients.size());
        
        int successCount = 0;
        int failedCount = 0;
        
        for (Member member : recipients) {
            try {
                sendMessage(member.getTelegramId(), message);
                successCount++;
                Thread.sleep(100); // Small delay to avoid rate limiting
            } catch (Exception e) {
                logger.error("Error broadcasting to member {}", member.getFullName(), e);
                failedCount++;
            }
        }
        
        logger.info("Broadcast completed: {} success, {} failed", successCount, failedCount);
    }
    
    public void sendMessageWithContactKeyboard(Long chatId, String text) {
        try {
            logger.info("Attempting to send message with contact keyboard to chat {}: {}", chatId, text.substring(0, Math.min(text.length(), 50)) + "...");
            
            SendMessage message = new SendMessage();
            message.setChatId(chatId.toString());
            message.setText(text);
            message.enableMarkdown(true);
            
            // Create keyboard with contact button
            ReplyKeyboardMarkup keyboardMarkup = new ReplyKeyboardMarkup();
            keyboardMarkup.setSelective(true);
            keyboardMarkup.setResizeKeyboard(true);
            keyboardMarkup.setOneTimeKeyboard(true);
            
            KeyboardRow keyboardRow = new KeyboardRow();
            KeyboardButton contactButton = new KeyboardButton();
            contactButton.setText("📱 Kirim Kontak");
            contactButton.setRequestContact(true);
            keyboardRow.add(contactButton);
            
            keyboardMarkup.setKeyboard(List.of(keyboardRow));
            message.setReplyMarkup(keyboardMarkup);
            
            logger.info("Executing send message with contact keyboard...");
            org.telegram.telegrambots.meta.api.objects.Message sentMessage = execute(message);
            
            logger.info("Message with contact keyboard sent successfully! Message ID: {}", sentMessage.getMessageId());
            
            // Save outgoing message
            saveOutgoingMessage(chatId, sentMessage.getMessageId().longValue(), text);
            
            logger.info("Message with contact keyboard sent to chat {}: {}", chatId, text);
        } catch (TelegramApiException e) {
            logger.error("Error sending message with contact keyboard to chat {}: {}", chatId, e.getMessage());
            logger.error("Error details: {}", e.getLocalizedMessage());
            if (e.getCause() != null) {
                logger.error("Root cause: {}", e.getCause().getMessage());
            }
        } catch (Exception e) {
            logger.error("Unexpected error sending message with contact keyboard to chat {}: {}", chatId, e.getMessage());
            logger.error("Error details: {}", e.getLocalizedMessage());
        }
    }
    
    public void sendMessageWithRemoveKeyboard(Long chatId, String text) {
        try {
            logger.info("Attempting to send message with remove keyboard to chat {}: {}", chatId, text.substring(0, Math.min(text.length(), 50)) + "...");
            
            SendMessage message = new SendMessage();
            message.setChatId(chatId.toString());
            message.setText(text);
            message.enableMarkdown(true);
            
            // Remove keyboard using ReplyKeyboardRemove
            ReplyKeyboardRemove keyboardRemove = new ReplyKeyboardRemove();
            keyboardRemove.setSelective(true);
            message.setReplyMarkup(keyboardRemove);
            
            logger.info("Executing send message with remove keyboard...");
            org.telegram.telegrambots.meta.api.objects.Message sentMessage = execute(message);
            
            logger.info("Message with remove keyboard sent successfully! Message ID: {}", sentMessage.getMessageId());
            
            // Save outgoing message
            saveOutgoingMessage(chatId, sentMessage.getMessageId().longValue(), text);
            
            logger.info("Message with remove keyboard sent to chat {}: {}", chatId, text);
        } catch (TelegramApiException e) {
            logger.error("Error sending message with remove keyboard to chat {}: {}", chatId, e.getMessage());
            logger.error("Error details: {}", e.getLocalizedMessage());
            if (e.getCause() != null) {
                logger.error("Root cause: {}", e.getCause().getMessage());
            }
        } catch (Exception e) {
            logger.error("Unexpected error sending message with remove keyboard to chat {}: {}", chatId, e.getMessage());
            logger.error("Error details: {}", e.getLocalizedMessage());
        }
    }
} 