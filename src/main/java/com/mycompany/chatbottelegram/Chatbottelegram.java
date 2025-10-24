/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.chatbottelegram;

import com.mycompany.chatbottelegram.bot.TelegramBot;
import com.mycompany.chatbottelegram.dao.UserDAO;
import com.mycompany.chatbottelegram.entity.User;
import com.mycompany.chatbottelegram.util.HibernateUtil;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Optional;

/**
 *
 * @author Abyan Ahmad
 */
public class Chatbottelegram {
    
    private static final Logger logger = LoggerFactory.getLogger(Chatbottelegram.class);
    
    // Bot configuration - change these values
    private static final String BOT_USERNAME = "PBO15073_BOT";
    private static final String BOT_TOKEN = "7527167207:AAFt39zzBxyNGT995QF4GmmDOMZ6nHaUQcU";
    
    private static TelegramBot telegramBot;
    private static UserDAO userDAO;
    
    public static void main(String[] args) {
        try {
            logger.info("Starting Chat Bot Telegram Application...");
            
            // Initialize database
            initializeDatabase();
            
            // Initialize DAO
            userDAO = new UserDAO();
            
            // Create default admin user if not exists
            createDefaultAdmin();
            
            // Show login dialog
            showLoginDialog();
            
        } catch (Exception e) {
            logger.error("Error starting application", e);
            JOptionPane.showMessageDialog(null, 
                "Error starting application: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    private static void initializeDatabase() {
        try {
            // Initialize Hibernate
            HibernateUtil.getSessionFactory();
            logger.info("Database initialized successfully");
        } catch (Exception e) {
            logger.error("Error initializing database", e);
            throw e;
        }
    }
    
    private static void createDefaultAdmin() {
        try {
            // Check if admin user exists
            Optional<User> adminUser = userDAO.findByUsername("admin");
            if (!adminUser.isPresent()) {
                // Create default admin user
                User admin = new User(
                    "admin",
                    BCrypt.hashpw("admin123", BCrypt.gensalt()),
                    "Administrator",
                    "admin@example.com",
                    User.UserRole.ADMIN
                );
                userDAO.save(admin);
                logger.info("Default admin user created: admin/admin123");
            }
        } catch (Exception e) {
            logger.error("Error creating default admin user", e);
        }
    }
    
    private static void showLoginDialog() {
        JDialog loginDialog = new JDialog((Frame) null, "Login", true);
        loginDialog.setLayout(new BorderLayout());
        loginDialog.setSize(300, 150);
        loginDialog.setLocationRelativeTo(null);
        loginDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JButton loginButton = new JButton("Login");
        JButton cancelButton = new JButton("Cancel");
        
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(loginButton);
        panel.add(cancelButton);
        
        loginDialog.add(panel, BorderLayout.CENTER);
        
        // Login button action
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword());
                
                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(loginDialog, 
                        "Username and password are required!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                try {
                    Optional<User> userOpt = userDAO.findByUsername(username);
                    if (userOpt.isPresent()) {
                        User user = userOpt.get();
                        if (BCrypt.checkpw(password, user.getPassword())) {
                            if (user.isActive()) {
                                loginDialog.dispose();
                                startApplication(user);
                            } else {
                                JOptionPane.showMessageDialog(loginDialog, 
                                    "User account is inactive!", 
                                    "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        } else {
                            JOptionPane.showMessageDialog(loginDialog, 
                                "Invalid password!", 
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(loginDialog, 
                            "User not found!", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    logger.error("Error during login", ex);
                    JOptionPane.showMessageDialog(loginDialog, 
                        "Login error: " + ex.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // Cancel button action
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        // Enter key action
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginButton.doClick();
            }
        });
        
        loginDialog.setVisible(true);
    }
    
    private static void startApplication(User currentUser) {
        try {
            logger.info("Starting application for user: {}", currentUser.getUsername());
            
            // Start Telegram Bot
            startTelegramBot();
            
            // Show Admin Panel
            SwingUtilities.invokeLater(() -> {
                try {
                    AdminPanel adminPanel = new AdminPanel();
                    adminPanel.setVisible(true);
                    logger.info("Admin Panel opened successfully");
                } catch (Exception e) {
                    logger.error("Error opening Admin Panel", e);
                    JOptionPane.showMessageDialog(null, 
                        "Error opening Admin Panel: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            
        } catch (Exception e) {
            logger.error("Error starting application", e);
            JOptionPane.showMessageDialog(null, 
                "Error starting application: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private static void startTelegramBot() {
        try {
            logger.info("Starting Telegram Bot with username: {} and token: {}", BOT_USERNAME, BOT_TOKEN.substring(0, 10) + "...");
            
            // Check if bot credentials are configured
            if ("your_bot_username".equals(BOT_USERNAME) || "your_bot_token".equals(BOT_TOKEN)) {
                logger.warn("Bot credentials not configured. Please update BOT_USERNAME and BOT_TOKEN in Chatbottelegram.java");
                JOptionPane.showMessageDialog(null, 
                    "Bot credentials not configured!\n\n" +
                    "Please update BOT_USERNAME and BOT_TOKEN in Chatbottelegram.java\n" +
                    "You can get these from @BotFather on Telegram", 
                    "Configuration Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Create bot instance
            logger.info("Creating TelegramBot instance...");
            telegramBot = new TelegramBot(BOT_USERNAME, BOT_TOKEN);
            
            // Create and register bot
            logger.info("Creating TelegramBotsApi...");
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            
            logger.info("Registering bot with Telegram servers...");
            botsApi.registerBot(telegramBot);
            
            logger.info("Telegram Bot started successfully: @{}", BOT_USERNAME);
            logger.info("Bot is now listening for messages...");
            
            // Test bot connection
            try {
                String botInfo = telegramBot.getMe().getFirstName();
                logger.info("Bot connection test successful. Bot name: {}", botInfo);
            } catch (Exception e) {
                logger.error("Bot connection test failed", e);
            }
            
        } catch (TelegramApiException e) {
            logger.error("Error starting Telegram Bot", e);
            JOptionPane.showMessageDialog(null, 
                "Error starting Telegram Bot: " + e.getMessage() + "\n\n" +
                "Please check your bot credentials and internet connection.\n" +
                "Error details: " + e.getLocalizedMessage(), 
                "Bot Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            logger.error("Error starting Telegram Bot", e);
            JOptionPane.showMessageDialog(null, 
                "Error starting Telegram Bot: " + e.getMessage() + "\n\n" +
                "Stack trace: " + e.getStackTrace()[0], 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static TelegramBot getTelegramBot() {
        return telegramBot;
    }
    
    public static void shutdown() {
        try {
            logger.info("Shutting down application...");
            
            // Shutdown Hibernate
            HibernateUtil.shutdown();
            
            logger.info("Application shutdown completed");
        } catch (Exception e) {
            logger.error("Error during shutdown", e);
        }
    }
}
