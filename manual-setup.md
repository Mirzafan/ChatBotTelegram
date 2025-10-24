# Manual Setup tanpa Maven

## Cara Manual Download Dependencies

### 1. Download JAR Files Manual

Karena Maven tidak bisa diakses, Anda perlu download dependencies manual:

#### **Telegram Bot API**
- Download: https://repo1.maven.org/maven2/org/telegram/telegrambots/6.8.0/telegrambots-6.8.0.jar
- Simpan di: `lib/telegrambots-6.8.0.jar`

#### **Hibernate Core**
- Download: https://repo1.maven.org/maven2/org/hibernate/orm/hibernate-core/6.4.4.Final/hibernate-core-6.4.4.Final.jar
- Simpan di: `lib/hibernate-core-6.4.4.Final.jar`

#### **H2 Database**
- Download: https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar
- Simpan di: `lib/h2-2.2.224.jar`

#### **BCrypt**
- Download: https://repo1.maven.org/maven2/org/mindrot/jbcrypt/0.4/jbcrypt-0.4.jar
- Simpan di: `lib/jbcrypt-0.4.jar`

#### **Logback Classic**
- Download: https://repo1.maven.org/maven2/ch/qos/logback/logback-classic/1.4.14/logback-classic-1.4.14.jar
- Simpan di: `lib/logback-classic-1.4.14.jar`

#### **SLF4J API**
- Download: https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar
- Simpan di: `lib/slf4j-api-2.0.9.jar`

#### **Jakarta Persistence API**
- Download: https://repo1.maven.org/maven2/jakarta/persistence/jakarta.persistence-api/3.1.0/jakarta.persistence-api-3.1.0.jar
- Simpan di: `lib/jakarta.persistence-api-3.1.0.jar`

### 2. Setup di NetBeans

#### **Step 1: Buat Folder lib**
```
1. Klik kanan pada project chatbottelegram
2. New → Folder
3. Beri nama: lib
```

#### **Step 2: Add JAR Files**
```
1. Klik kanan pada folder lib
2. Add JAR/Folder
3. Pilih semua JAR files yang sudah didownload
4. Klik Open
```

#### **Step 3: Add to Classpath**
```
1. Klik kanan pada project
2. Properties
3. Libraries
4. Pastikan semua JAR files ada di Classpath
```

### 3. Compile dan Run

#### **Step 1: Clean Project**
```
1. Klik kanan project → Clean
2. Tunggu sampai selesai
```

#### **Step 2: Build Project**
```
1. Klik kanan project → Build
2. Atau tekan F11
3. Tunggu sampai build selesai
```

#### **Step 3: Run Project**
```
1. Klik kanan project → Run
2. Atau tekan F6
3. Login dengan admin/admin123
```

## Troubleshooting

### **Error: "Cannot find symbol"**
- Pastikan semua JAR files sudah ditambahkan ke classpath
- Restart NetBeans setelah menambah JAR files

### **Error: "ClassNotFoundException"**
- Cek apakah JAR file ada di folder lib
- Pastikan JAR file sudah ditambahkan ke Libraries

### **Error: "No main class found"**
- Klik kanan project → Properties → Run
- Set Main Class: `com.mycompany.chatbottelegram.Chatbottelegram`

## Alternatif: Gunakan IDE Lain

Jika NetBeans masih bermasalah, coba:

### **IntelliJ IDEA**
1. Download Community Edition (gratis)
2. Open project
3. Import Maven project
4. Auto-download dependencies

### **Eclipse**
1. Download Eclipse IDE for Java Developers
2. Import → Existing Maven Projects
3. Auto-download dependencies

### **VS Code**
1. Install Java Extension Pack
2. Open folder project
3. Install Maven extension
4. Auto-download dependencies 