# Troubleshooting: Masalah Kirim Kontak

## Masalah: "Ketika kirim kontak tidak terjadi apa-apa"

### 🔍 **Langkah Debugging:**

#### 1. **Jalankan Test Database**
```bash
test-database.bat
```
- Memverifikasi koneksi database
- Test MemberDAO functionality
- Pastikan tidak ada error database

#### 2. **Jalankan Test Contact Debug**
```bash
test-contact-debug.bat
```
- Menjalankan bot dengan logging detail
- Monitor console output saat kirim kontak
- Cek apakah pesan kontak diterima

#### 3. **Periksa Log File**
- Buka file `logs/application.log`
- Cari log dengan keyword "CONTACT" atau "contact"
- Periksa error messages

### 🐛 **Kemungkinan Penyebab:**

#### 1. **Database Error**
- Koneksi database gagal
- MemberDAO tidak berfungsi
- Transaction rollback

#### 2. **Bot Registration Error**
- Bot tidak terdaftar dengan benar
- Token atau username salah
- Koneksi internet bermasalah

#### 3. **Contact Object Null**
- Data kontak tidak valid
- Telegram API tidak mengirim data kontak
- Format kontak tidak sesuai

#### 4. **Member Not Found**
- User belum terdaftar sebagai member
- Telegram ID tidak cocok
- Database belum diinisialisasi

### 🔧 **Solusi:**

#### **Solusi 1: Restart Bot**
1. Stop aplikasi
2. Jalankan `test-database.bat` untuk verifikasi database
3. Jalankan `test-contact-debug.bat` untuk test kontak
4. Monitor log output

#### **Solusi 2: Periksa Bot Credentials**
1. Pastikan bot token benar
2. Pastikan bot username benar
3. Test bot dengan @BotFather

#### **Solusi 3: Clear Database**
1. Hapus file database H2 (jika ada)
2. Restart aplikasi
3. Biarkan database terbuat ulang

#### **Solusi 4: Test Manual**
1. Kirim pesan teks ke bot
2. Pastikan bot merespons
3. Kirim `/register` command
4. Tekan tombol kontak
5. Monitor console output

### 📋 **Checklist Debugging:**

- [ ] Database connection OK
- [ ] Bot credentials valid
- [ ] Bot registered successfully
- [ ] User exists in database
- [ ] Contact message received
- [ ] MemberDAO update successful
- [ ] Success message sent

### 🚨 **Error Messages:**

#### "Contact object is null"
- Bot tidak menerima data kontak
- Cek koneksi internet
- Restart bot

#### "Member not found"
- User belum terdaftar
- Kirim pesan teks dulu
- Cek database

#### "Error updating member"
- Database connection error
- Jalankan `test-database.bat`
- Restart aplikasi

### 📞 **Test Commands:**

1. **Test Database:**
   ```bash
   test-database.bat
   ```

2. **Test Contact:**
   ```bash
   test-contact-debug.bat
   ```

3. **Test Full App:**
   ```bash
   run-app.bat
   ```

### 🔍 **Monitoring:**

1. **Console Output** - Perhatikan log messages
2. **Database** - Cek tabel members
3. **Telegram** - Pastikan bot online
4. **Network** - Cek koneksi internet

### 📝 **Log Analysis:**

Cari log messages ini:
- `"Processing CONTACT message"`
- `"Contact received - Phone:"`
- `"Member verified successfully"`
- `"Error in handleContactMessage"`

### 🎯 **Expected Flow:**

1. User kirim kontak → `"Processing CONTACT message"`
2. Bot terima data → `"Contact received - Phone: ..."`
3. Bot cari member → `"Found member: ..."`
4. Bot update member → `"Member verified successfully"`
5. Bot kirim sukses → `"Sending success message"`

### ⚠️ **Common Issues:**

1. **Bot tidak merespons sama sekali**
   - Cek bot token dan username
   - Restart aplikasi

2. **Tombol kontak tidak muncul**
   - Cek method `sendMessageWithContactKeyboard()`
   - Pastikan keyboard markup benar

3. **Verifikasi gagal**
   - Cek database connection
   - Monitor log untuk error

4. **Pesan sukses tidak dikirim**
   - Cek method `sendMessageWithRemoveKeyboard()`
   - Pastikan tidak ada exception

### 📞 **Support:**

Jika masalah masih berlanjut:
1. Jalankan semua test scripts
2. Capture log output
3. Screenshot error messages
4. Cek koneksi internet dan bot status 