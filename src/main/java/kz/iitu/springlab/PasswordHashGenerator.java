package kz.iitu.springlab;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        System.out.println("STUDENT HASH:");
        System.out.println(encoder.encode("student123"));

        System.out.println("ADMIN HASH:");
        System.out.println(encoder.encode("admin123"));

        System.out.println("STUDENT HASH AGAIN:");
        System.out.println(encoder.encode("student123"));
    }
}