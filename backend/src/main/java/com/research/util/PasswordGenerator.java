package com.research.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
        
        System.out.println("admin123 的 BCrypt 哈希值:");
        System.out.println(encoder.encode("admin123"));
        
        System.out.println("\nteacher123 的 BCrypt 哈希值:");
        System.out.println(encoder.encode("teacher123"));
    }
}
