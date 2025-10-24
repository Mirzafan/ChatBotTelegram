package com.mycompany.chatbottelegram;

import javax.swing.*;
import java.awt.*;
import com.mycompany.chatbottelegram.dao.UserDAO;
import com.mycompany.chatbottelegram.entity.User;
import javax.swing.table.DefaultTableModel;
import java.time.format.DateTimeFormatter;
import java.util.List;
import com.mycompany.chatbottelegram.dao.MemberDAO;
import com.mycompany.chatbottelegram.entity.Member;
import com.mycompany.chatbottelegram.dao.KeywordDAO;
import com.mycompany.chatbottelegram.entity.Keyword;
import com.mycompany.chatbottelegram.dao.MessageDAO;
import com.mycompany.chatbottelegram.entity.Message;
import com.mycompany.chatbottelegram.dao.BroadcastDAO;
import com.mycompany.chatbottelegram.entity.Broadcast;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import javax.swing.ListSelectionModel;
import com.mycompany.chatbottelegram.bot.TelegramBot;
import org.mindrot.jbcrypt.BCrypt;

public class AdminPanel extends JFrame {
    private JTabbedPane tabbedPane;
    private JTable userTable;
    private DefaultTableModel userTableModel;
    private JTable memberTable;
    private DefaultTableModel memberTableModel;
    private JTable keywordTable;
    private DefaultTableModel keywordTableModel;
    private JTable messageTable;
    private DefaultTableModel messageTableModel;
    private JTable broadcastTable;
    private DefaultTableModel broadcastTableModel;

    public AdminPanel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // fallback ke default
        }

        setTitle("Admin Panel Chatbot Telegram");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("User", createUserPanel());
        tabbedPane.addTab("Member", createMemberPanel());
        tabbedPane.addTab("Keyword", createKeywordPanel());
        tabbedPane.addTab("Pesan", createMessagePanel());
        tabbedPane.addTab("Broadcast", createBroadcastPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Manajemen User"), BorderLayout.NORTH);

        // Kolom tabel
        String[] columnNames = {"ID", "Username", "Nama", "Email", "Role", "Status", "Created At"};
        userTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        JScrollPane scrollPane = new JScrollPane(userTable);

        // Panel tombol CRUD
        JPanel buttonPanel = new JPanel();
        JButton btnAdd = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Hapus");
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);

        // Load data user dari database
        loadUserTable();

        // Aksi tombol Tambah
        btnAdd.addActionListener(e -> showAddUserDialog());

        // Aksi tombol Edit
        btnEdit.addActionListener(e -> showEditUserDialog());

        // Aksi tombol Hapus
        btnDelete.addActionListener(e -> showDeleteUserDialog());

        // Ubah urutan add ke panel: buttonPanel dulu, baru scrollPane tabel
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadUserTable() {
        UserDAO userDAO = new UserDAO();
        List<User> users = userDAO.findAll();
        userTableModel.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (User user : users) {
            userTableModel.addRow(new Object[] {
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive() ? "Aktif" : "Nonaktif",
                user.getCreatedAt() != null ? dtf.format(user.getCreatedAt()) : ""
            });
        }
    }

    private void showAddUserDialog() {
        JTextField tfUsername = new JTextField();
        JTextField tfFullName = new JTextField();
        JTextField tfEmail = new JTextField();
        JPasswordField pfPassword = new JPasswordField();
        JComboBox<User.UserRole> cbRole = new JComboBox<>(User.UserRole.values());
        JCheckBox cbActive = new JCheckBox("Aktif", true);

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Username:"));
        panel.add(tfUsername);
        panel.add(new JLabel("Nama Lengkap:"));
        panel.add(tfFullName);
        panel.add(new JLabel("Email:"));
        panel.add(tfEmail);
        panel.add(new JLabel("Password:"));
        panel.add(pfPassword);
        panel.add(new JLabel("Role:"));
        panel.add(cbRole);
        panel.add(cbActive);

        int result = JOptionPane.showConfirmDialog(this, panel, "Tambah User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String username = tfUsername.getText().trim();
            String fullName = tfFullName.getText().trim();
            String email = tfEmail.getText().trim();
            String password = new String(pfPassword.getPassword());
            User.UserRole role = (User.UserRole) cbRole.getSelectedItem();
            boolean isActive = cbActive.isSelected();

            if (username.isEmpty() || fullName.isEmpty() || password.isEmpty() || role == null) {
                JOptionPane.showMessageDialog(this, "Semua field wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Simpan ke database
            try {
                String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
                User user = new User(username, hashedPassword, fullName, email, role);
                user.setActive(isActive);
                UserDAO userDAO = new UserDAO();
                userDAO.save(user);
                loadUserTable();
                JOptionPane.showMessageDialog(this, "User berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menambah user: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditUserDialog() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih user yang akan diedit!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long userId = (Long) userTable.getValueAt(selectedRow, 0);
        UserDAO userDAO = new UserDAO();
        User user = userDAO.findById(userId).orElse(null);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "User tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField tfUsername = new JTextField(user.getUsername());
        JTextField tfFullName = new JTextField(user.getFullName());
        JTextField tfEmail = new JTextField(user.getEmail());
        JPasswordField pfPassword = new JPasswordField();
        JComboBox<User.UserRole> cbRole = new JComboBox<>(User.UserRole.values());
        cbRole.setSelectedItem(user.getRole());
        JCheckBox cbActive = new JCheckBox("Aktif", user.isActive());

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Username:"));
        panel.add(tfUsername);
        panel.add(new JLabel("Nama Lengkap:"));
        panel.add(tfFullName);
        panel.add(new JLabel("Email:"));
        panel.add(tfEmail);
        panel.add(new JLabel("Password (kosongkan jika tidak diubah):"));
        panel.add(pfPassword);
        panel.add(new JLabel("Role:"));
        panel.add(cbRole);
        panel.add(cbActive);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String username = tfUsername.getText().trim();
            String fullName = tfFullName.getText().trim();
            String email = tfEmail.getText().trim();
            String password = new String(pfPassword.getPassword());
            User.UserRole role = (User.UserRole) cbRole.getSelectedItem();
            boolean isActive = cbActive.isSelected();

            if (username.isEmpty() || fullName.isEmpty() || role == null) {
                JOptionPane.showMessageDialog(this, "Username, Nama, dan Role wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Update ke database
            try {
                user.setUsername(username);
                user.setFullName(fullName);
                user.setEmail(email);
                if (!password.isEmpty()) {
                    String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
                    user.setPassword(hashedPassword);
                }
                user.setRole(role);
                user.setActive(isActive);
                userDAO.update(user);
                loadUserTable();
                JOptionPane.showMessageDialog(this, "User berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengupdate user: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showDeleteUserDialog() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih user yang akan dihapus!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long userId = (Long) userTable.getValueAt(selectedRow, 0);
        String username = (String) userTable.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus user '" + username + "'?", 
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                UserDAO userDAO = new UserDAO();
                userDAO.delete(userId);
                loadUserTable();
                JOptionPane.showMessageDialog(this, "User berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus user: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createMemberPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Manajemen Member"), BorderLayout.NORTH);

        // Kolom tabel
        String[] columnNames = {"ID", "Telegram ID", "Username", "Nama", "Phone", "Status", "Verified", "Created At"};
        memberTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        memberTable = new JTable(memberTableModel);
        JScrollPane scrollPane = new JScrollPane(memberTable);

        // Panel tombol CRUD
        JPanel buttonPanel = new JPanel();
        JButton btnAdd = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Hapus");
        JButton btnVerify = new JButton("Verifikasi");
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnVerify);

        // Load data member dari database
        loadMemberTable();

        // Aksi tombol
        btnAdd.addActionListener(e -> showAddMemberDialog());
        btnEdit.addActionListener(e -> showEditMemberDialog());
        btnDelete.addActionListener(e -> showDeleteMemberDialog());
        btnVerify.addActionListener(e -> verifySelectedMember());

        // Ubah urutan add ke panel: buttonPanel dulu, baru scrollPane tabel
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadMemberTable() {
        MemberDAO memberDAO = new MemberDAO();
        List<Member> members = memberDAO.findAll();
        memberTableModel.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Member member : members) {
            memberTableModel.addRow(new Object[] {
                member.getId(),
                member.getTelegramId(),
                member.getUsername() != null ? "@" + member.getUsername() : "",
                member.getFullName(),
                member.getPhoneNumber() != null ? member.getPhoneNumber() : "",
                member.isActive() ? "Aktif" : "Nonaktif",
                member.isVerified() ? "Ya" : "Tidak",
                member.getCreatedAt() != null ? dtf.format(member.getCreatedAt()) : ""
            });
        }
    }

    private void showAddMemberDialog() {
        JTextField tfTelegramId = new JTextField();
        JTextField tfUsername = new JTextField();
        JTextField tfFirstName = new JTextField();
        JTextField tfLastName = new JTextField();
        JTextField tfPhone = new JTextField();
        JCheckBox cbActive = new JCheckBox("Aktif", true);
        JCheckBox cbVerified = new JCheckBox("Terverifikasi", false);

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Telegram ID:"));
        panel.add(tfTelegramId);
        panel.add(new JLabel("Username (tanpa @):"));
        panel.add(tfUsername);
        panel.add(new JLabel("Nama Depan:"));
        panel.add(tfFirstName);
        panel.add(new JLabel("Nama Belakang:"));
        panel.add(tfLastName);
        panel.add(new JLabel("Nomor Telepon:"));
        panel.add(tfPhone);
        panel.add(cbActive);
        panel.add(cbVerified);

        int result = JOptionPane.showConfirmDialog(this, panel, "Tambah Member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String telegramIdStr = tfTelegramId.getText().trim();
            String username = tfUsername.getText().trim();
            String firstName = tfFirstName.getText().trim();
            String lastName = tfLastName.getText().trim();
            String phone = tfPhone.getText().trim();
            boolean isActive = cbActive.isSelected();
            boolean isVerified = cbVerified.isSelected();

            if (telegramIdStr.isEmpty() || firstName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Telegram ID dan Nama Depan wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Long telegramId = Long.parseLong(telegramIdStr);
                Member member = new Member(telegramId, firstName, lastName, username.isEmpty() ? null : username);
                member.setPhoneNumber(phone.isEmpty() ? null : phone);
                member.setActive(isActive);
                member.setVerified(isVerified);
                
                MemberDAO memberDAO = new MemberDAO();
                memberDAO.save(member);
                loadMemberTable();
                JOptionPane.showMessageDialog(this, "Member berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Telegram ID harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menambah member: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditMemberDialog() {
        int selectedRow = memberTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih member yang akan diedit!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long memberId = (Long) memberTable.getValueAt(selectedRow, 0);
        MemberDAO memberDAO = new MemberDAO();
        Member member = memberDAO.findById(memberId).orElse(null);
        if (member == null) {
            JOptionPane.showMessageDialog(this, "Member tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField tfTelegramId = new JTextField(member.getTelegramId().toString());
        JTextField tfUsername = new JTextField(member.getUsername() != null ? member.getUsername() : "");
        JTextField tfFirstName = new JTextField(member.getFirstName());
        JTextField tfLastName = new JTextField(member.getLastName() != null ? member.getLastName() : "");
        JTextField tfPhone = new JTextField(member.getPhoneNumber() != null ? member.getPhoneNumber() : "");
        JCheckBox cbActive = new JCheckBox("Aktif", member.isActive());
        JCheckBox cbVerified = new JCheckBox("Terverifikasi", member.isVerified());

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Telegram ID:"));
        panel.add(tfTelegramId);
        panel.add(new JLabel("Username (tanpa @):"));
        panel.add(tfUsername);
        panel.add(new JLabel("Nama Depan:"));
        panel.add(tfFirstName);
        panel.add(new JLabel("Nama Belakang:"));
        panel.add(tfLastName);
        panel.add(new JLabel("Nomor Telepon:"));
        panel.add(tfPhone);
        panel.add(cbActive);
        panel.add(cbVerified);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String telegramIdStr = tfTelegramId.getText().trim();
            String username = tfUsername.getText().trim();
            String firstName = tfFirstName.getText().trim();
            String lastName = tfLastName.getText().trim();
            String phone = tfPhone.getText().trim();
            boolean isActive = cbActive.isSelected();
            boolean isVerified = cbVerified.isSelected();

            if (telegramIdStr.isEmpty() || firstName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Telegram ID dan Nama Depan wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Long telegramId = Long.parseLong(telegramIdStr);
                member.setTelegramId(telegramId);
                member.setUsername(username.isEmpty() ? null : username);
                member.setFirstName(firstName);
                member.setLastName(lastName.isEmpty() ? null : lastName);
                member.setPhoneNumber(phone.isEmpty() ? null : phone);
                member.setActive(isActive);
                member.setVerified(isVerified);
                
                memberDAO.update(member);
                loadMemberTable();
                JOptionPane.showMessageDialog(this, "Member berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Telegram ID harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengupdate member: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showDeleteMemberDialog() {
        int selectedRow = memberTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih member yang akan dihapus!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long memberId = (Long) memberTable.getValueAt(selectedRow, 0);
        String memberName = (String) memberTable.getValueAt(selectedRow, 3);

        int result = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus member '" + memberName + "'?", 
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                MemberDAO memberDAO = new MemberDAO();
                memberDAO.delete(memberId);
                loadMemberTable();
                JOptionPane.showMessageDialog(this, "Member berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus member: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void verifySelectedMember() {
        int selectedRow = memberTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih member yang akan diverifikasi!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long memberId = (Long) memberTable.getValueAt(selectedRow, 0);
        String memberName = (String) memberTable.getValueAt(selectedRow, 3);
        String verifiedStatus = (String) memberTable.getValueAt(selectedRow, 6);

        if ("Ya".equals(verifiedStatus)) {
            JOptionPane.showMessageDialog(this, "Member '" + memberName + "' sudah terverifikasi!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin memverifikasi member '" + memberName + "'?", 
            "Konfirmasi Verifikasi", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                MemberDAO memberDAO = new MemberDAO();
                Member member = memberDAO.findById(memberId).orElse(null);
                if (member != null) {
                    member.setVerified(true);
                    memberDAO.update(member);
                    loadMemberTable();
                    JOptionPane.showMessageDialog(this, "Member berhasil diverifikasi!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal memverifikasi member: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createKeywordPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Manajemen Keyword & Jawaban"), BorderLayout.NORTH);

        // Kolom tabel
        String[] columnNames = {"ID", "Keyword", "Response", "Active", "Regex", "Case Sensitive", "Priority", "Usage Count", "Created At"};
        keywordTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        keywordTable = new JTable(keywordTableModel);
        JScrollPane scrollPane = new JScrollPane(keywordTable);

        // Panel tombol CRUD
        JPanel buttonPanel = new JPanel();
        JButton btnAdd = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Hapus");
        JButton btnToggleActive = new JButton("Toggle Active");
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnToggleActive);

        // Load data keyword dari database
        loadKeywordTable();

        // Aksi tombol
        btnAdd.addActionListener(e -> showAddKeywordDialog());
        btnEdit.addActionListener(e -> showEditKeywordDialog());
        btnDelete.addActionListener(e -> showDeleteKeywordDialog());
        btnToggleActive.addActionListener(e -> toggleKeywordActive());

        // Ubah urutan add ke panel: buttonPanel dulu, baru scrollPane tabel
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadKeywordTable() {
        KeywordDAO keywordDAO = new KeywordDAO();
        List<Keyword> keywords = keywordDAO.findAll();
        keywordTableModel.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Keyword keyword : keywords) {
            // Truncate response if too long
            String response = keyword.getResponse();
            if (response.length() > 50) {
                response = response.substring(0, 47) + "...";
            }
            
            keywordTableModel.addRow(new Object[] {
                keyword.getId(),
                keyword.getKeyword(),
                response,
                keyword.isActive() ? "Ya" : "Tidak",
                keyword.isRegex() ? "Ya" : "Tidak",
                keyword.isCaseSensitive() ? "Ya" : "Tidak",
                keyword.getPriority(),
                keyword.getUsageCount(),
                keyword.getCreatedAt() != null ? dtf.format(keyword.getCreatedAt()) : ""
            });
        }
    }

    private void showAddKeywordDialog() {
    JTextField tfKeyword = new JTextField();
    JTextArea taResponse = new JTextArea(5, 30);
    taResponse.setLineWrap(true);
    taResponse.setWrapStyleWord(true);
    JScrollPane responseScrollPane = new JScrollPane(taResponse);
    
    JCheckBox cbActive = new JCheckBox("Aktif", true);
    JCheckBox cbRegex = new JCheckBox("Regex Pattern", false);
    JCheckBox cbCaseSensitive = new JCheckBox("Case Sensitive", false);
    JTextField tfPriority = new JTextField("0");

    // Ganti GridLayout dengan BoxLayout untuk fleksibilitas lebih
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));  // Menggunakan BoxLayout

    panel.add(new JLabel("Keyword:"));
    panel.add(tfKeyword);
    panel.add(new JLabel("Response:"));
    panel.add(responseScrollPane);
    panel.add(cbActive);
    panel.add(cbRegex);
    panel.add(cbCaseSensitive);
    panel.add(new JLabel("Priority (0-100):"));
    panel.add(tfPriority);

    // Tombol Simpan dan Batal
    JPanel buttonPanel = new JPanel();
    JButton btnSimpan = new JButton("Simpan");
    JButton btnBatal = new JButton("Batal");

    buttonPanel.add(btnSimpan);
    buttonPanel.add(btnBatal);

    // Menambahkan tombol ke panel utama
    panel.add(buttonPanel);

    // Membuat JScrollPane untuk memastikan form bisa digulirkan jika komponen banyak
    JScrollPane scrollPane = new JScrollPane(panel);
    scrollPane.setPreferredSize(new Dimension(400, 300));  // Tentukan ukuran

    // Menampilkan dialog dengan form dan tombol
    int result = JOptionPane.showConfirmDialog(this, scrollPane, "Tambah Keyword", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    if (result == JOptionPane.OK_OPTION) {
        String keyword = tfKeyword.getText().trim();
        String response = taResponse.getText().trim();
        boolean isActive = cbActive.isSelected();
        boolean isRegex = cbRegex.isSelected();
        boolean isCaseSensitive = cbCaseSensitive.isSelected();
        String priorityStr = tfPriority.getText().trim();

        if (keyword.isEmpty() || response.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keyword dan Response wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int priority = Integer.parseInt(priorityStr);
            if (priority < 0 || priority > 100) {
                JOptionPane.showMessageDialog(this, "Priority harus antara 0-100!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Keyword newKeyword = new Keyword(keyword, response, isRegex, isCaseSensitive);
            newKeyword.setActive(isActive);
            newKeyword.setPriority(priority);

            // Simpan ke database
            KeywordDAO keywordDAO = new KeywordDAO();
            keywordDAO.save(newKeyword);
            loadKeywordTable();
            JOptionPane.showMessageDialog(this, "Keyword berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Priority harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah keyword: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}


  private void showEditKeywordDialog() {
    int selectedRow = keywordTable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Pilih keyword yang akan diedit!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    Long keywordId = (Long) keywordTable.getValueAt(selectedRow, 0);
    KeywordDAO keywordDAO = new KeywordDAO();
    Keyword keyword = keywordDAO.findById(keywordId).orElse(null);
    if (keyword == null) {
        JOptionPane.showMessageDialog(this, "Keyword tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    JTextField tfKeyword = new JTextField(keyword.getKeyword());
    JTextArea taResponse = new JTextArea(keyword.getResponse(), 5, 30);
    taResponse.setLineWrap(true);
    taResponse.setWrapStyleWord(true);
    JScrollPane responseScrollPane = new JScrollPane(taResponse);
    
    JCheckBox cbActive = new JCheckBox("Aktif", keyword.isActive());
    JCheckBox cbRegex = new JCheckBox("Regex Pattern", keyword.isRegex());
    JCheckBox cbCaseSensitive = new JCheckBox("Case Sensitive", keyword.isCaseSensitive());
    JTextField tfPriority = new JTextField(String.valueOf(keyword.getPriority()));

    // Ganti GridLayout dengan BoxLayout untuk fleksibilitas lebih
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));  // Menggunakan BoxLayout agar lebih fleksibel

    panel.add(new JLabel("Keyword:"));
    panel.add(tfKeyword);
    panel.add(new JLabel("Response:"));
    panel.add(responseScrollPane);
    panel.add(cbActive);
    panel.add(cbRegex);
    panel.add(cbCaseSensitive);
    panel.add(new JLabel("Priority (0-100):"));
    panel.add(tfPriority);

    // Menambahkan tombol simpan dan batal
    JPanel buttonPanel = new JPanel();
    JButton btnSimpan = new JButton("Simpan");
    JButton btnBatal = new JButton("Batal");

    buttonPanel.add(btnSimpan);
    buttonPanel.add(btnBatal);

    // Menambahkan tombol ke panel utama
    panel.add(buttonPanel);

    // Membuat JScrollPane untuk memastikan form bisa digulirkan jika komponen banyak
    JScrollPane scrollPane = new JScrollPane(panel);
    scrollPane.setPreferredSize(new Dimension(400, 300));  // Tentukan ukuran

    // Menampilkan dialog dengan form dan tombol
    int result = JOptionPane.showConfirmDialog(this, scrollPane, "Edit Keyword", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    if (result == JOptionPane.OK_OPTION) {
        String keywordText = tfKeyword.getText().trim();
        String response = taResponse.getText().trim();
        boolean isActive = cbActive.isSelected();
        boolean isRegex = cbRegex.isSelected();
        boolean isCaseSensitive = cbCaseSensitive.isSelected();
        String priorityStr = tfPriority.getText().trim();

        if (keywordText.isEmpty() || response.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keyword dan Response wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int priority = Integer.parseInt(priorityStr);
            if (priority < 0 || priority > 100) {
                JOptionPane.showMessageDialog(this, "Priority harus antara 0-100!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            keyword.setKeyword(keywordText);
            keyword.setResponse(response);
            keyword.setActive(isActive);
            keyword.setRegex(isRegex);
            keyword.setCaseSensitive(isCaseSensitive);
            keyword.setPriority(priority);
            
            keywordDAO.update(keyword);
            loadKeywordTable();
            JOptionPane.showMessageDialog(this, "Keyword berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Priority harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengupdate keyword: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}


    private void showDeleteKeywordDialog() {
        int selectedRow = keywordTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih keyword yang akan dihapus!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long keywordId = (Long) keywordTable.getValueAt(selectedRow, 0);
        String keywordText = (String) keywordTable.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus keyword '" + keywordText + "'?", 
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                KeywordDAO keywordDAO = new KeywordDAO();
                keywordDAO.delete(keywordId);
                loadKeywordTable();
                JOptionPane.showMessageDialog(this, "Keyword berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus keyword: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void toggleKeywordActive() {
        int selectedRow = keywordTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih keyword yang akan diubah statusnya!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long keywordId = (Long) keywordTable.getValueAt(selectedRow, 0);
        String keywordText = (String) keywordTable.getValueAt(selectedRow, 1);
        String activeStatus = (String) keywordTable.getValueAt(selectedRow, 3);

        try {
            KeywordDAO keywordDAO = new KeywordDAO();
            Keyword keyword = keywordDAO.findById(keywordId).orElse(null);
            if (keyword != null) {
                boolean newStatus = !keyword.isActive();
                keyword.setActive(newStatus);
                keywordDAO.update(keyword);
                loadKeywordTable();
                JOptionPane.showMessageDialog(this, 
                    "Status keyword '" + keywordText + "' berhasil diubah menjadi " + (newStatus ? "Aktif" : "Nonaktif") + "!", 
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah status keyword: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createMessagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Kelola Pesan Masuk, Keluar & History Pesan"), BorderLayout.NORTH);

        // Kolom tabel
        String[] columnNames = {"ID", "Message ID", "Chat ID", "Member", "Type", "Direction", "Content", "Processed", "Created At"};
        messageTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        messageTable = new JTable(messageTableModel);
        JScrollPane scrollPane = new JScrollPane(messageTable);

        // Panel tombol
        JPanel buttonPanel = new JPanel();
        JButton btnRefresh = new JButton("Refresh");
        JButton btnViewDetail = new JButton("View Detail");
        JButton btnMarkProcessed = new JButton("Mark Processed");
        JButton btnFilterIncoming = new JButton("Filter Incoming");
        JButton btnFilterOutgoing = new JButton("Filter Outgoing");
        JButton btnShowAll = new JButton("Show All");
        JButton btnDelete = new JButton("Hapus");
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnViewDetail);
        buttonPanel.add(btnMarkProcessed);
        buttonPanel.add(btnFilterIncoming);
        buttonPanel.add(btnFilterOutgoing);
        buttonPanel.add(btnShowAll);
        buttonPanel.add(btnDelete);

        // Load data message dari database
        loadMessageTable();

        // Aksi tombol
        btnRefresh.addActionListener(e -> loadMessageTable());
        btnViewDetail.addActionListener(e -> showMessageDetail());
        btnMarkProcessed.addActionListener(e -> markMessageProcessed());
        btnFilterIncoming.addActionListener(e -> filterMessages(Message.Direction.INCOMING));
        btnFilterOutgoing.addActionListener(e -> filterMessages(Message.Direction.OUTGOING));
        btnShowAll.addActionListener(e -> loadMessageTable());
        btnDelete.addActionListener(e -> showDeleteMessageDialog());

        // Set selection mode for multi-select
        messageTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // Ubah urutan add ke panel: buttonPanel dulu, baru scrollPane tabel
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadMessageTable() {
        MessageDAO messageDAO = new MessageDAO();
        List<Message> messages = messageDAO.findAll();
        loadMessageTableData(messages);
    }

    private void loadMessageTableData(List<Message> messages) {
        messageTableModel.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (Message message : messages) {
            // Truncate content if too long
            String content = message.getContent();
            if (content.length() > 50) {
                content = content.substring(0, 47) + "...";
            }
            
            String memberName = message.getMember() != null ? message.getMember().getFullName() : "System";
            
            messageTableModel.addRow(new Object[] {
                message.getId(),
                message.getMessageId(),
                message.getChatId(),
                memberName,
                message.getMessageType().toString(),
                message.getDirection().toString(),
                content,
                message.isProcessed() ? "Ya" : "Tidak",
                message.getCreatedAt() != null ? dtf.format(message.getCreatedAt()) : ""
            });
        }
    }

    private void showMessageDetail() {
        int selectedRow = messageTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pesan yang akan dilihat detailnya!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long messageId = (Long) messageTable.getValueAt(selectedRow, 0);
        MessageDAO messageDAO = new MessageDAO();
        Message message = messageDAO.findById(messageId).orElse(null);
        if (message == null) {
            JOptionPane.showMessageDialog(this, "Pesan tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create detail dialog
        JDialog dialog = new JDialog(this, "Detail Pesan", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);

        // Create text area for content
        JTextArea contentArea = new JTextArea(message.getContent());
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        JScrollPane contentScrollPane = new JScrollPane(contentArea);

        // Create info panel
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 10, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String memberName = message.getMember() != null ? message.getMember().getFullName() : "System";
        String memberUsername = message.getMember() != null && message.getMember().getUsername() != null ? 
            "@" + message.getMember().getUsername() : "Tidak ada";
        
        infoPanel.add(new JLabel("Message ID:"));
        infoPanel.add(new JLabel(message.getMessageId().toString()));
        infoPanel.add(new JLabel("Chat ID:"));
        infoPanel.add(new JLabel(message.getChatId().toString()));
        infoPanel.add(new JLabel("Member:"));
        infoPanel.add(new JLabel(memberName + " (" + memberUsername + ")"));
        infoPanel.add(new JLabel("Type:"));
        infoPanel.add(new JLabel(message.getMessageType().toString()));
        infoPanel.add(new JLabel("Direction:"));
        infoPanel.add(new JLabel(message.getDirection().toString()));
        infoPanel.add(new JLabel("Processed:"));
        infoPanel.add(new JLabel(message.isProcessed() ? "Ya" : "Tidak"));
        infoPanel.add(new JLabel("Created At:"));
        infoPanel.add(new JLabel(message.getCreatedAt() != null ? dtf.format(message.getCreatedAt()) : ""));
        if (message.getProcessedAt() != null) {
            infoPanel.add(new JLabel("Processed At:"));
            infoPanel.add(new JLabel(dtf.format(message.getProcessedAt())));
        }

        dialog.add(infoPanel, BorderLayout.NORTH);
        dialog.add(new JLabel("Content:"), BorderLayout.CENTER);
        dialog.add(contentScrollPane, BorderLayout.SOUTH);

        // Add close button
        JButton closeButton = new JButton("Tutup");
        closeButton.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeButton);
        dialog.add(buttonPanel, BorderLayout.EAST);

        dialog.setVisible(true);
    }

    private void markMessageProcessed() {
        int selectedRow = messageTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pesan yang akan ditandai sebagai processed!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long messageId = (Long) messageTable.getValueAt(selectedRow, 0);
        String processedStatus = (String) messageTable.getValueAt(selectedRow, 7);

        if ("Ya".equals(processedStatus)) {
            JOptionPane.showMessageDialog(this, "Pesan sudah ditandai sebagai processed!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            MessageDAO messageDAO = new MessageDAO();
            Message message = messageDAO.findById(messageId).orElse(null);
            if (message != null) {
                message.setProcessed(true);
                messageDAO.update(message);
                loadMessageTable();
                JOptionPane.showMessageDialog(this, "Pesan berhasil ditandai sebagai processed!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menandai pesan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filterMessages(Message.Direction direction) {
        MessageDAO messageDAO = new MessageDAO();
        List<Message> messages;
        
        if (direction == Message.Direction.INCOMING) {
            messages = messageDAO.findByDirection(Message.Direction.INCOMING);
        } else if (direction == Message.Direction.OUTGOING) {
            messages = messageDAO.findByDirection(Message.Direction.OUTGOING);
        } else {
            messages = messageDAO.findAll();
        }
        
        loadMessageTableData(messages);
        JOptionPane.showMessageDialog(this, 
            "Menampilkan " + messages.size() + " pesan " + direction.toString().toLowerCase(), 
            "Filter Applied", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showDeleteMessageDialog() {
        int[] selectedRows = messageTable.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesan yang akan dihapus!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
            "Apakah Anda yakin ingin menghapus " + selectedRows.length + " pesan terpilih?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                MessageDAO messageDAO = new MessageDAO();
                // Ambil semua ID pesan yang dipilih
                for (int row : selectedRows) {
                    Long messageId = (Long) messageTable.getValueAt(row, 0);
                    messageDAO.delete(messageId);
                }
                loadMessageTable();
                JOptionPane.showMessageDialog(this, "Pesan berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus pesan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createBroadcastPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Kelola Broadcast Pesan"), BorderLayout.NORTH);

        // Kolom tabel
        String[] columnNames = {"ID", "Title", "Message", "Type", "Status", "Scheduled At", "Sent At", "Total Recipients", "Sent Count", "Failed Count", "Created By", "Created At"};
        broadcastTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        broadcastTable = new JTable(broadcastTableModel);
        JScrollPane scrollPane = new JScrollPane(broadcastTable);

        // Panel tombol
        JPanel buttonPanel = new JPanel();
        JButton btnAdd = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Hapus");
        JButton btnSendNow = new JButton("Send Now");
        JButton btnSchedule = new JButton("Schedule");
        JButton btnRefresh = new JButton("Refresh");
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSendNow);
        buttonPanel.add(btnSchedule);
        buttonPanel.add(btnRefresh);

        // Load data broadcast dari database
        loadBroadcastTable();

        // Aksi tombol
        btnAdd.addActionListener(e -> showAddBroadcastDialog());
        btnEdit.addActionListener(e -> showEditBroadcastDialog());
        btnDelete.addActionListener(e -> showDeleteBroadcastDialog());
        btnSendNow.addActionListener(e -> sendBroadcastNow());
        btnSchedule.addActionListener(e -> scheduleBroadcast());
        btnRefresh.addActionListener(e -> loadBroadcastTable());

        // Ubah urutan add ke panel: buttonPanel dulu, baru scrollPane tabel
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadBroadcastTable() {
        BroadcastDAO broadcastDAO = new BroadcastDAO();
        List<Broadcast> broadcasts = broadcastDAO.findAll();
        broadcastTableModel.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Broadcast broadcast : broadcasts) {
            // Truncate message if too long
            String message = broadcast.getMessage();
            if (message.length() > 30) {
                message = message.substring(0, 27) + "...";
            }
            
            String createdBy = broadcast.getCreatedBy() != null ? broadcast.getCreatedBy().getFullName() : "System";
            String scheduledAt = broadcast.getScheduledAt() != null ? dtf.format(broadcast.getScheduledAt()) : "";
            String sentAt = broadcast.getSentAt() != null ? dtf.format(broadcast.getSentAt()) : "";
            
            broadcastTableModel.addRow(new Object[] {
                broadcast.getId(),
                broadcast.getTitle(),
                message,
                broadcast.getMessageType().toString(),
                broadcast.getStatus().toString(),
                scheduledAt,
                sentAt,
                broadcast.getTotalRecipients(),
                broadcast.getSentCount(),
                broadcast.getFailedCount(),
                createdBy,
                broadcast.getCreatedAt() != null ? dtf.format(broadcast.getCreatedAt()) : ""
            });
        }
    }

    private void showAddBroadcastDialog() {
        JTextField tfTitle = new JTextField();
        JTextArea taMessage = new JTextArea(5, 30);
        taMessage.setLineWrap(true);
        taMessage.setWrapStyleWord(true);
        JScrollPane messageScrollPane = new JScrollPane(taMessage);
        
        JComboBox<Message.MessageType> cbMessageType = new JComboBox<>(Message.MessageType.values());
        cbMessageType.setSelectedItem(Message.MessageType.TEXT);
        
        JTextField tfScheduledAt = new JTextField();
        tfScheduledAt.setToolTipText("Format: yyyy-MM-dd HH:mm (kosongkan untuk kirim sekarang)");

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Title:"));
        panel.add(tfTitle);
        panel.add(new JLabel("Message:"));
        panel.add(messageScrollPane);
        panel.add(new JLabel("Message Type:"));
        panel.add(cbMessageType);
        panel.add(new JLabel("Scheduled At (optional):"));
        panel.add(tfScheduledAt);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setPreferredSize(new Dimension(400, 350));
        int result = JOptionPane.showConfirmDialog(this, scrollPane, "Tambah Broadcast", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String title = tfTitle.getText().trim();
            String message = taMessage.getText().trim();
            Message.MessageType messageType = (Message.MessageType) cbMessageType.getSelectedItem();
            String scheduledAtStr = tfScheduledAt.getText().trim();

            if (title.isEmpty() || message.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title dan Message wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Broadcast broadcast = new Broadcast(title, message, null); // TODO: Get current user
                broadcast.setMessageType(messageType);
                
                if (!scheduledAtStr.isEmpty()) {
                    LocalDateTime scheduledAt = LocalDateTime.parse(scheduledAtStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                    broadcast.setScheduledAt(scheduledAt);
                    broadcast.setStatus(Broadcast.BroadcastStatus.SCHEDULED);
                } else {
                    broadcast.setStatus(Broadcast.BroadcastStatus.DRAFT);
                }
                
                BroadcastDAO broadcastDAO = new BroadcastDAO();
                broadcastDAO.save(broadcast);
                loadBroadcastTable();
                JOptionPane.showMessageDialog(this, "Broadcast berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Format tanggal tidak valid! Gunakan format: yyyy-MM-dd HH:mm", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menambah broadcast: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditBroadcastDialog() {
        int selectedRow = broadcastTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih broadcast yang akan diedit!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long broadcastId = (Long) broadcastTable.getValueAt(selectedRow, 0);
        BroadcastDAO broadcastDAO = new BroadcastDAO();
        Broadcast broadcast = broadcastDAO.findById(broadcastId).orElse(null);
        if (broadcast == null) {
            JOptionPane.showMessageDialog(this, "Broadcast tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if broadcast can be edited
        if (broadcast.getStatus() == Broadcast.BroadcastStatus.SENDING || 
            broadcast.getStatus() == Broadcast.BroadcastStatus.COMPLETED) {
            JOptionPane.showMessageDialog(this, "Broadcast yang sedang dikirim atau sudah selesai tidak dapat diedit!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField tfTitle = new JTextField(broadcast.getTitle());
        JTextArea taMessage = new JTextArea(broadcast.getMessage(), 5, 30);
        taMessage.setLineWrap(true);
        taMessage.setWrapStyleWord(true);
        JScrollPane messageScrollPane = new JScrollPane(taMessage);
        
        JComboBox<Message.MessageType> cbMessageType = new JComboBox<>(Message.MessageType.values());
        cbMessageType.setSelectedItem(broadcast.getMessageType());
        
        JTextField tfScheduledAt = new JTextField();
        if (broadcast.getScheduledAt() != null) {
            tfScheduledAt.setText(broadcast.getScheduledAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        tfScheduledAt.setToolTipText("Format: yyyy-MM-dd HH:mm (kosongkan untuk kirim sekarang)");

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Title:"));
        panel.add(tfTitle);
        panel.add(new JLabel("Message:"));
        panel.add(messageScrollPane);
        panel.add(new JLabel("Message Type:"));
        panel.add(cbMessageType);
        panel.add(new JLabel("Scheduled At (optional):"));
        panel.add(tfScheduledAt);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setPreferredSize(new Dimension(400, 350));
        int result = JOptionPane.showConfirmDialog(this, scrollPane, "Edit Broadcast", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String title = tfTitle.getText().trim();
            String message = taMessage.getText().trim();
            Message.MessageType messageType = (Message.MessageType) cbMessageType.getSelectedItem();
            String scheduledAtStr = tfScheduledAt.getText().trim();

            if (title.isEmpty() || message.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title dan Message wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                broadcast.setTitle(title);
                broadcast.setMessage(message);
                broadcast.setMessageType(messageType);
                
                if (!scheduledAtStr.isEmpty()) {
                    LocalDateTime scheduledAt = LocalDateTime.parse(scheduledAtStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                    broadcast.setScheduledAt(scheduledAt);
                    broadcast.setStatus(Broadcast.BroadcastStatus.SCHEDULED);
                } else {
                    broadcast.setScheduledAt(null);
                    broadcast.setStatus(Broadcast.BroadcastStatus.DRAFT);
                }
                
                broadcastDAO.update(broadcast);
                loadBroadcastTable();
                JOptionPane.showMessageDialog(this, "Broadcast berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Format tanggal tidak valid! Gunakan format: yyyy-MM-dd HH:mm", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengupdate broadcast: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showDeleteBroadcastDialog() {
        int selectedRow = broadcastTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih broadcast yang akan dihapus!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long broadcastId = (Long) broadcastTable.getValueAt(selectedRow, 0);
        String broadcastTitle = (String) broadcastTable.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus broadcast '" + broadcastTitle + "'?", 
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                BroadcastDAO broadcastDAO = new BroadcastDAO();
                broadcastDAO.delete(broadcastId);
                loadBroadcastTable();
                JOptionPane.showMessageDialog(this, "Broadcast berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus broadcast: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void sendBroadcastNow() {
        int selectedRow = broadcastTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih broadcast yang akan dikirim!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long broadcastId = (Long) broadcastTable.getValueAt(selectedRow, 0);
        String broadcastTitle = (String) broadcastTable.getValueAt(selectedRow, 1);
        String status = (String) broadcastTable.getValueAt(selectedRow, 4);

        if ("SENDING".equals(status) || "COMPLETED".equals(status)) {
            JOptionPane.showMessageDialog(this, "Broadcast sudah dikirim atau sedang dalam proses!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin mengirim broadcast '" + broadcastTitle + "' sekarang?", 
            "Konfirmasi Kirim", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                BroadcastDAO broadcastDAO = new BroadcastDAO();
                Broadcast broadcast = broadcastDAO.findById(broadcastId).orElse(null);
                if (broadcast != null) {
                    broadcast.setStatus(Broadcast.BroadcastStatus.SENDING);
                    broadcast.setSentAt(LocalDateTime.now());
                    broadcastDAO.update(broadcast);

                    // --- Kirim ke member aktif/terverifikasi ---
                    MemberDAO memberDAO = new MemberDAO();
                    List<Member> recipients = memberDAO.findVerifiedMembers(); // atau findActiveMembers()
                    int successCount = 0;
                    int failedCount = 0;
                    if (recipients.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Tidak ada member yang akan menerima broadcast.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        // Pastikan instance TelegramBot sudah ada dan benar
                        TelegramBot bot = com.mycompany.chatbottelegram.Chatbottelegram.getTelegramBot();
                        bot.broadcastMessage(broadcast.getMessage(), recipients);
                        successCount = recipients.size(); // Sederhana, asumsikan semua sukses
                    }
                    broadcast.setStatus(Broadcast.BroadcastStatus.COMPLETED);
                    broadcast.setSentCount(successCount);
                    broadcast.setFailedCount(failedCount);
                    broadcastDAO.update(broadcast);
                    loadBroadcastTable();
                    JOptionPane.showMessageDialog(this, "Broadcast berhasil dikirim ke " + successCount + " member!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengirim broadcast: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void scheduleBroadcast() {
        int selectedRow = broadcastTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih broadcast yang akan dijadwalkan!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Long broadcastId = (Long) broadcastTable.getValueAt(selectedRow, 0);
        String broadcastTitle = (String) broadcastTable.getValueAt(selectedRow, 1);

        JTextField tfScheduledAt = new JTextField();
        tfScheduledAt.setToolTipText("Format: yyyy-MM-dd HH:mm");

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Schedule Broadcast: " + broadcastTitle));
        panel.add(new JLabel("Scheduled At:"));
        panel.add(tfScheduledAt);

        int result = JOptionPane.showConfirmDialog(this, panel, "Schedule Broadcast", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String scheduledAtStr = tfScheduledAt.getText().trim();

            if (scheduledAtStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Scheduled At wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                LocalDateTime scheduledAt = LocalDateTime.parse(scheduledAtStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                
                BroadcastDAO broadcastDAO = new BroadcastDAO();
                Broadcast broadcast = broadcastDAO.findById(broadcastId).orElse(null);
                if (broadcast != null) {
                    broadcast.setScheduledAt(scheduledAt);
                    broadcast.setStatus(Broadcast.BroadcastStatus.SCHEDULED);
                    broadcastDAO.update(broadcast);
                    loadBroadcastTable();
                    JOptionPane.showMessageDialog(this, "Broadcast berhasil dijadwalkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Format tanggal tidak valid! Gunakan format: yyyy-MM-dd HH:mm", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menjadwalkan broadcast: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AdminPanel().setVisible(true);
        });
    }
} 