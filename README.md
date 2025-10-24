# Chat Bot Telegram Application

Aplikasi Chat Bot Telegram yang lengkap dengan fitur admin panel untuk mengelola bot, member, keyword, pesan, dan broadcast.

## Fitur Utama

### Modul Bot
- ✅ Menerima dan mengirim pesan otomatis
- ✅ Broadcast pesan ke semua member
- ✅ Verifikasi member (tidak bisa chat jika belum terdaftar)
- ✅ Respons otomatis berdasarkan keyword
- ✅ Support berbagai tipe pesan (TEXT, PHOTO, VIDEO, AUDIO, DOCUMENT, STICKER, LOCATION, CONTACT)

### Modul Admin
- ✅ Kelola User (CRUD dengan role management)
- ✅ Kelola Member (CRUD dengan verifikasi)
- ✅ Kelola Keyword & Jawaban (CRUD dengan regex support)
- ✅ Kelola pesan masuk, keluar & history pesan
- ✅ Kelola broadcast pesan (draft, scheduled, sending, completed)

## Teknologi yang Digunakan

- **Java 24** - Bahasa pemrograman utama
- **Maven** - Build tool dan dependency management
- **Hibernate 6.4.4** - ORM untuk database
- **H2 Database** - Database embedded
- **Telegram Bot API 6.8.0** - API untuk Telegram Bot
- **Swing** - GUI untuk admin panel
- **BCrypt** - Password hashing
- **SLF4J + Logback** - Logging framework

## Struktur Project

```
chatbottelegram/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/mycompany/chatbottelegram/
│   │   │       ├── bot/
│   │   │       │   └── TelegramBot.java          # Bot utama
│   │   │       ├── dao/
│   │   │       │   ├── UserDAO.java              # Data Access User
│   │   │       │   ├── MemberDAO.java            # Data Access Member
│   │   │       │   ├── KeywordDAO.java           # Data Access Keyword
│   │   │       │   ├── MessageDAO.java           # Data Access Message
│   │   │       │   └── BroadcastDAO.java         # Data Access Broadcast
│   │   │       ├── entity/
│   │   │       │   ├── User.java                 # Entity User
│   │   │       │   ├── Member.java               # Entity Member
│   │   │       │   ├── Keyword.java              # Entity Keyword
│   │   │       │   ├── Message.java              # Entity Message
│   │   │       │   └── Broadcast.java            # Entity Broadcast
│   │   │       ├── util/
│   │   │       │   └── HibernateUtil.java        # Database utility
│   │   │       ├── AdminPanel.java               # GUI Admin Panel
│   │   │       └── Chatbottelegram.java          # Main class
│   │   └── resources/
│   │       └── hibernate.cfg.xml                 # Konfigurasi database
│   └── test/                                     # Unit tests
├── pom.xml                                       # Maven configuration
└── README.md                                     # Dokumentasi ini
```

## Cara Menjalankan

### 1. Prerequisites
- Java 24 atau lebih tinggi
- Maven 3.6 atau lebih tinggi
- Telegram Bot Token (dari @BotFather)

### 2. Setup Bot Telegram
1. Buka Telegram dan chat dengan @BotFather
2. Kirim `/newbot` untuk membuat bot baru
3. Ikuti instruksi untuk memberikan nama dan username bot
4. Catat Bot Token yang diberikan

### 3. Konfigurasi Aplikasi
1. Buka file `src/main/java/com/mycompany/chatbottelegram/Chatbottelegram.java`
2. Ganti nilai `BOT_USERNAME` dan `BOT_TOKEN` dengan kredensial bot Anda:
```java
private static final String BOT_USERNAME = "your_bot_username";
private static final String BOT_TOKEN = "your_bot_token";
```

### 4. Build dan Run
```bash
# Build project
mvn clean compile

# Run aplikasi
mvn exec:java

# Atau build JAR dan run
mvn clean package
java -jar target/chatbottelegram-1.0-SNAPSHOT.jar
```

### 5. Login
- Username: `admin`
- Password: `admin123`

## Fitur Detail

### 1. Tab User Management
- **Tambah User**: Form input user baru dengan role (ADMIN, MODERATOR, USER)
- **Edit User**: Edit data user termasuk password
- **Hapus User**: Konfirmasi hapus user
- **Tabel**: Menampilkan ID, Username, Full Name, Email, Role, Status, Created At

### 2. Tab Member Management
- **Tambah Member**: Form input member Telegram baru
- **Edit Member**: Edit data member
- **Verifikasi Member**: Tombol khusus untuk verifikasi member
- **Hapus Member**: Konfirmasi hapus member
- **Tabel**: Menampilkan ID, Telegram ID, Username, Nama, Phone, Status, Verified, Created At

### 3. Tab Keyword Management
- **Tambah Keyword**: Form input keyword dengan response, regex, case sensitive, priority
- **Edit Keyword**: Edit keyword dan response
- **Toggle Active**: Mengubah status aktif/nonaktif keyword
- **Hapus Keyword**: Konfirmasi hapus keyword
- **Tabel**: Menampilkan ID, Keyword, Response, Active, Regex, Case Sensitive, Priority, Usage Count, Created At

### 4. Tab Message Management
- **Refresh**: Memuat ulang data pesan
- **View Detail**: Dialog detail pesan lengkap
- **Mark Processed**: Menandai pesan sebagai sudah diproses
- **Filter**: Filter pesan berdasarkan direction (Incoming/Outgoing)
- **Tabel**: Menampilkan ID, Message ID, Chat ID, Member, Type, Direction, Content, Processed, Created At

### 5. Tab Broadcast Management
- **Tambah Broadcast**: Form input broadcast dengan scheduling
- **Edit Broadcast**: Edit broadcast (hanya untuk status DRAFT/SCHEDULED)
- **Send Now**: Kirim broadcast sekarang
- **Schedule**: Jadwalkan broadcast untuk waktu tertentu
- **Hapus Broadcast**: Konfirmasi hapus broadcast
- **Tabel**: Menampilkan ID, Title, Message, Type, Status, Scheduled At, Sent At, Total Recipients, Sent Count, Failed Count, Created By, Created At

## Database Schema

### Tabel Users
- `id` (Primary Key)
- `username` (Unique)
- `password` (Hashed)
- `full_name`
- `email` (Unique)
- `role` (ADMIN, MODERATOR, USER)
- `is_active`
- `created_at`
- `updated_at`

### Tabel Members
- `id` (Primary Key)
- `telegram_id` (Unique)
- `username`
- `first_name`
- `last_name`
- `phone_number`
- `is_verified`
- `is_active`
- `last_activity`
- `created_at`
- `updated_at`

### Tabel Keywords
- `id` (Primary Key)
- `keyword`
- `response` (TEXT)
- `is_active`
- `is_regex`
- `case_sensitive`
- `priority`
- `usage_count`
- `created_at`
- `updated_at`

### Tabel Messages
- `id` (Primary Key)
- `message_id`
- `chat_id`
- `member_id` (Foreign Key)
- `message_type` (TEXT, PHOTO, VIDEO, AUDIO, DOCUMENT, STICKER, LOCATION, CONTACT)
- `direction` (INCOMING, OUTGOING)
- `content` (TEXT)
- `is_processed`
- `processed_at`
- `created_at`

### Tabel Broadcasts
- `id` (Primary Key)
- `title`
- `message` (TEXT)
- `message_type`
- `status` (DRAFT, SCHEDULED, SENDING, COMPLETED, FAILED, CANCELLED)
- `scheduled_at`
- `sent_at`
- `total_recipients`
- `sent_count`
- `failed_count`
- `created_by` (Foreign Key)
- `created_at`
- `updated_at`

## Bot Commands

### Commands untuk Member
- `/start` - Memulai bot
- `/help` - Menampilkan menu bantuan
- `/profile` - Lihat profil member
- `/info` - Informasi bot
- `/register` - Daftar member baru

### Fitur Bot
- **Auto Response**: Bot akan merespons otomatis berdasarkan keyword yang dikonfigurasi
- **Member Verification**: Member harus terverifikasi sebelum bisa menggunakan fitur bot
- **Broadcast**: Admin bisa mengirim pesan broadcast ke semua member
- **Message History**: Semua pesan masuk dan keluar tersimpan di database

## Troubleshooting

### 1. Bot tidak bisa start
- Pastikan BOT_USERNAME dan BOT_TOKEN sudah dikonfigurasi dengan benar
- Pastikan koneksi internet stabil
- Cek log aplikasi untuk error detail

### 2. Database error
- Pastikan Java 24 terinstall
- Pastikan Maven dependencies terdownload dengan benar
- Cek file `hibernate.cfg.xml` untuk konfigurasi database

### 3. Admin Panel tidak bisa dibuka
- Pastikan login dengan kredensial yang benar
- Cek apakah user account aktif
- Cek log aplikasi untuk error detail

### 4. Bot tidak merespons
- Pastikan bot sudah di-start dengan benar
- Cek apakah member sudah terverifikasi
- Cek konfigurasi keyword di admin panel

## Pengembangan

### Menambah Fitur Baru
1. Buat entity baru di package `entity`
2. Buat DAO baru di package `dao`
3. Tambahkan tab baru di `AdminPanel.java`
4. Update `hibernate.cfg.xml` untuk mapping entity baru

### Customization
- **Database**: Ganti H2 dengan database lain (MySQL, PostgreSQL) di `hibernate.cfg.xml`
- **GUI**: Modifikasi `AdminPanel.java` untuk tampilan yang berbeda
- **Bot Logic**: Modifikasi `TelegramBot.java` untuk logika bot yang berbeda

## License

Project ini dibuat untuk keperluan edukasi dan pengembangan aplikasi Chat Bot Telegram.

## Support

Untuk pertanyaan atau masalah, silakan buat issue di repository ini atau hubungi developer.

---

**Note**: Pastikan untuk mengamankan kredensial bot dan tidak membagikan BOT_TOKEN ke publik. 