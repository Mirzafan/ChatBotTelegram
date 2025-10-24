# Java Version Fix - Build Error Resolution

## Masalah: "release version 24 not supported"

### 🔍 **Penyebab Masalah:**

Error ini terjadi karena:
- `pom.xml` dikonfigurasi untuk Java version 24
- Sistem Anda menggunakan JDK 23
- Maven mencoba compile dengan Java 24 yang tidak tersedia

### ✅ **Perbaikan yang Dilakukan:**

#### 1. **Update pom.xml Configuration**
- Mengubah `<maven.compiler.release>` dari `24` ke `23`
- Mengubah `<source>` dan `<target>` dari `24` ke `23`
- Menyesuaikan dengan JDK yang terinstall

#### 2. **Created Helper Scripts**
- `check-java.bat` - Batch script untuk cek Java version
- `check-java.ps1` - PowerShell script dengan detail lebih lengkap

### 🔧 **Cara Mengatasi:**

#### **Langkah 1: Verifikasi Java Installation**
```bash
check-java.bat
```
atau
```powershell
.\check-java.ps1
```

#### **Langkah 2: Clean and Build**
```bash
mvn clean compile
```

#### **Langkah 3: Jika Masih Error**

**Option A: Update JAVA_HOME**
```bash
set JAVA_HOME=C:\Program Files\Java\jdk-23
```

**Option B: Use Maven Wrapper**
```bash
.\mvnw.cmd clean compile
```

**Option C: Force Java Version**
```bash
mvn clean compile -Dmaven.compiler.release=23
```

### 📋 **Java Version Compatibility:**

| Java Version | Maven Compiler Plugin | Status |
|--------------|----------------------|---------|
| Java 8       | 3.8.0+               | ✅ Supported |
| Java 11      | 3.8.0+               | ✅ Supported |
| Java 17      | 3.8.0+               | ✅ Supported |
| Java 21      | 3.11.0+              | ✅ Supported |
| Java 23      | 3.11.0+              | ✅ Supported |
| Java 24      | 3.12.0+              | ⚠️ Requires newer plugin |

### 🛠️ **Manual Configuration:**

Jika perlu mengubah Java version secara manual:

#### **Edit pom.xml:**
```xml
<properties>
    <maven.compiler.release>23</maven.compiler.release>
</properties>

<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.11.0</version>
    <configuration>
        <source>23</source>
        <target>23</target>
    </configuration>
</plugin>
```

#### **Environment Variables:**
```bash
# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-23
set PATH=%JAVA_HOME%\bin;%PATH%

# Linux/Mac
export JAVA_HOME=/usr/lib/jvm/java-23-openjdk
export PATH=$JAVA_HOME/bin:$PATH
```

### 🔍 **Troubleshooting:**

#### **Error: "Java version not supported"**
1. Cek Java version: `java -version`
2. Update pom.xml sesuai Java version
3. Restart IDE/terminal

#### **Error: "Maven not found"**
1. Install Maven atau gunakan Maven Wrapper
2. Set MAVEN_HOME environment variable
3. Add Maven to PATH

#### **Error: "JAVA_HOME not set"**
1. Set JAVA_HOME environment variable
2. Point ke JDK directory (bukan JRE)
3. Restart terminal/IDE

### 📞 **Test Commands:**

#### **Check Java Version:**
```bash
java -version
javac -version
```

#### **Check Maven:**
```bash
mvn -version
```

#### **Check Environment:**
```bash
echo %JAVA_HOME%
echo %PATH%
```

#### **Build Project:**
```bash
mvn clean compile
```

### 🎯 **Expected Output:**

Setelah perbaikan, build seharusnya berhasil:
```
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  X.XXX s
[INFO] Finished at: 2025-06-29T18:XX:XX+07:00
[INFO] ------------------------------------------------------------------------
```

### ⚠️ **Common Issues:**

1. **Multiple Java versions installed**
   - Pastikan JAVA_HOME mengarah ke JDK yang benar
   - Cek PATH variable

2. **IDE using different Java version**
   - Set project SDK di IDE
   - Restart IDE setelah perubahan

3. **Maven using wrong Java version**
   - Set JAVA_HOME environment variable
   - Restart terminal/command prompt

### 📝 **Files Modified:**

- `pom.xml` - Updated Java version configuration
- `check-java.bat` - Java version check script
- `check-java.ps1` - PowerShell version check script

### 🚀 **Next Steps:**

1. **Run check script:**
   ```bash
   check-java.bat
   ```

2. **Build project:**
   ```bash
   mvn clean compile
   ```

3. **Run application:**
   ```bash
   run-app.bat
   ```

4. **Test contact functionality:**
   ```bash
   test-contact-debug.bat
   ```

### 📞 **Support:**

Jika masih ada masalah:
1. Jalankan `check-java.bat` dan share output
2. Cek error messages lengkap
3. Verifikasi Java installation
4. Restart IDE dan terminal 