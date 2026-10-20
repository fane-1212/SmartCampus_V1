package com.smartcampus;

public class Main {
    public static void main(String[] args) {
        LoginService service = new LoginService();

        boolean result = service.authenticate("demo-user", "demo-password");

        System.out.println(
            "SmartCampus LoginService demonstration: "
            + (result ? "VALID" : "INVALID")
        );
    }
} 
// Test du webhook Jenkins Maven