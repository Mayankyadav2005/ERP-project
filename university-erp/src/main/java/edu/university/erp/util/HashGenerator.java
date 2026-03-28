package edu.university.erp.util;

public class HashGenerator {
    public static void main(String[] args) {
        System.out.println("=== GENERATING NEW HASHES ===");
        
        // Generate hash for admin123
        String adminHash = PasswordHasher.hashPassword("admin123");
        System.out.println("Hash for 'admin123':");
        System.out.println(adminHash);
        
        System.out.println("\n-----------------------------------\n");
        
        // Generate hash for password123
        String userHash = PasswordHasher.hashPassword("password123");
        System.out.println("Hash for 'password123':");
        System.out.println(userHash);
        
        System.out.println("=================================");
    }
}
