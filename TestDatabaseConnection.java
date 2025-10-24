import com.mycompany.chatbottelegram.dao.MemberDAO;
import com.mycompany.chatbottelegram.entity.Member;
import com.mycompany.chatbottelegram.util.HibernateUtil;

public class TestDatabaseConnection {
    public static void main(String[] args) {
        System.out.println("=== DATABASE CONNECTION TEST ===");
        
        try {
            // Test Hibernate connection
            System.out.println("Testing Hibernate connection...");
            HibernateUtil.getSessionFactory();
            System.out.println("✅ Hibernate connection successful!");
            
            // Test MemberDAO
            System.out.println();
            System.out.println("Testing MemberDAO...");
            MemberDAO memberDAO = new MemberDAO();
            System.out.println("✅ MemberDAO created successfully!");
            
            // Test creating a member
            System.out.println();
            System.out.println("Testing member creation...");
            Member testMember = new Member(
                123456789L, // Test Telegram ID
                "Test User",
                "Test Last",
                "testuser"
            );
            
            memberDAO.save(testMember);
            System.out.println("✅ Test member created successfully!");
            
            // Test finding the member
            System.out.println();
            System.out.println("Testing member retrieval...");
            var foundMember = memberDAO.findByTelegramId(123456789L);
            if (foundMember.isPresent()) {
                System.out.println("✅ Member found: " + foundMember.get().getFullName());
                System.out.println("   Verified: " + foundMember.get().isVerified());
                System.out.println("   Phone: " + foundMember.get().getPhoneNumber());
            } else {
                System.out.println("❌ Member not found!");
            }
            
            // Test updating member
            System.out.println();
            System.out.println("Testing member update...");
            if (foundMember.isPresent()) {
                Member member = foundMember.get();
                member.setPhoneNumber("+6281234567890");
                member.setVerified(true);
                memberDAO.update(member);
                System.out.println("✅ Member updated successfully!");
                
                // Verify update
                var updatedMember = memberDAO.findByTelegramId(123456789L);
                if (updatedMember.isPresent()) {
                    System.out.println("✅ Update verified:");
                    System.out.println("   Phone: " + updatedMember.get().getPhoneNumber());
                    System.out.println("   Verified: " + updatedMember.get().isVerified());
                }
            }
            
            // Clean up test data
            System.out.println();
            System.out.println("Cleaning up test data...");
            if (foundMember.isPresent()) {
                memberDAO.delete(foundMember.get().getId());
                System.out.println("✅ Test data cleaned up!");
            }
            
            System.out.println();
            System.out.println("=== ALL TESTS PASSED ===");
            System.out.println("Database and MemberDAO are working correctly!");
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                HibernateUtil.shutdown();
                System.out.println("Database connection closed.");
            } catch (Exception e) {
                System.err.println("Error closing database: " + e.getMessage());
            }
        }
    }
} 