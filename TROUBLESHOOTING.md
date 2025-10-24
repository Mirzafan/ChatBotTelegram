# Troubleshooting Guide - Telegram Bot

## Bot Tidak Menjawab

Jika bot `@Pbo15080bot` tidak menjawab, ikuti langkah-langkah berikut:

### 1. Periksa Log Aplikasi

Setelah menjalankan aplikasi, periksa file log di:
- **Console NetBeans** - untuk melihat log real-time
- **File log**: `logs/chatbot.log` - untuk melihat log lengkap

### 2. Langkah-langkah Debugging

#### A. Pastikan Bot Terdaftar dengan Benar
1. Jalankan aplikasi di NetBeans
2. Login dengan `admin/admin123`
3. Periksa console untuk pesan:
   ```
   Telegram Bot started successfully: @Pbo15080bot
   Bot is now listening for messages...
   Bot connection test successful. Bot name: [nama bot]
   ```

#### B. Test Bot di Telegram
1. Buka Telegram
2. Cari bot `@Pbo15080bot`
3. Klik **Start** atau kirim pesan `/start`
4. Periksa console untuk melihat apakah pesan diterima

#### C. Periksa Pesan Error
Jika ada error, periksa:
- **Token bot** - pastikan token benar
- **Koneksi internet** - pastikan aplikasi bisa mengakses Telegram API
- **Firewall** - pastikan tidak ada blokir koneksi

### 3. Pesan Log yang Harus Muncul

#### Saat Bot Start:
```
Starting Telegram Bot with username: Pbo15080bot and token: 7728158540...
Creating TelegramBot instance...
Creating TelegramBotsApi...
Registering bot with Telegram servers...
Telegram Bot started successfully: @Pbo15080bot
Bot is now listening for messages...
Bot connection test successful. Bot name: [nama bot]
```

#### Saat Menerima Pesan:
```
Received update: [update_id]
Message received from [nama] (ID: [user_id]) in chat [chat_id]
Processing text message: [pesan]
Attempting to send message to chat [chat_id]: [response]...
Message sent successfully! Message ID: [message_id]
```

### 4. Solusi Umum

#### A. Bot Tidak Start
- Periksa token bot di `Chatbottelegram.java`
- Pastikan koneksi internet stabil
- Restart aplikasi

#### B. Bot Start Tapi Tidak Menjawab
- Periksa apakah ada error di console
- Pastikan bot tidak di-block oleh user
- Coba kirim pesan `/start` lagi

#### C. Error Database
- Pastikan H2 database bisa dibuat
- Periksa permission folder project
- Restart aplikasi

### 5. Test Manual

#### Test 1: Bot Connection
```java
// Di console, coba:
telegramBot.getMe().getFirstName()
```

#### Test 2: Send Message
```java
// Di console, coba:
telegramBot.sendMessage(chatId, "Test message");
```

### 6. Kontak Support

Jika masalah masih berlanjut:
1. Simpan log lengkap dari `logs/chatbot.log`
2. Screenshot error di console NetBeans
3. Jelaskan langkah-langkah yang sudah dilakukan

### 7. Konfigurasi Bot

Pastikan bot sudah dikonfigurasi dengan benar di @BotFather:
- **Username**: `Pbo15080bot`
- **Token**: `7728158540:AAFCzfRIQ_VL089onrVozm9VD0lB97cqkLg`
- **Privacy Mode**: Disabled (untuk group chat)
- **Inline Mode**: Optional

### 8. Perintah Bot yang Tersedia

- `/start` - Memulai bot
- `/help` - Menu bantuan
- `/profile` - Lihat profil
- `/info` - Informasi bot
- `/register` - Daftar member baru 