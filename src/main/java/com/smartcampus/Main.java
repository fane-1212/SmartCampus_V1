package com.smartcampus;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class Main {
    // Compteur pour SC-19
    private static int failedAttempts = 0;

    public static void main(String[] args) throws IOException {
        // Création du serveur HTTP sur le port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        // Route /login (Modifiée pour SC-19)
        server.createContext("/login", exchange -> {
            String response;
            int statusCode;

            if (failedAttempts >= 3) {
                response = "Compte bloque. Trop de tentatives echouees.";
                statusCode = 429; // Code HTTP 429: Too Many Requests
            } else {
                boolean isPasswordCorrect = false; // Simulation d'un échec pour tester
                
                if (isPasswordCorrect) {
                    response = "Bienvenue sur la page de login SmartCampus !";
                    statusCode = 200;
                    failedAttempts = 0;
                } else {
                    failedAttempts++;
                    response = "Identifiants incorrects. Tentative " + failedAttempts + "/3";
                    statusCode = 401; // Code HTTP 401: Unauthorized
                }
            }
            exchange.sendResponseHeaders(statusCode, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });
        
        // Route /logout (SC-16)
        server.createContext("/logout", exchange -> {
            String response = "Deconnexion reussie. A bientot !";
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });

        // Route /health (pour les sondes de santé)
        server.createContext("/health", exchange -> {
            String response = "OK";
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });

        server.setExecutor(null); 
        server.start();
        System.out.println("Serveur SmartCampus demarre sur le port 8080...");
    }
}