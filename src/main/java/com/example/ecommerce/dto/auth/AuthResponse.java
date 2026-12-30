package com.example.ecommerce.dto.auth;

public class AuthResponse {

    private String message;
    private String username;
    private Integer customerId;

    public AuthResponse(String message, String username) {this(message, username, null);}

    public AuthResponse(String message, String username, Integer customerId) {
        this.message = message;
        this.username = username;
        this.customerId = customerId;
    }

    public String getMessage() {return message;}

    public String getUsername() {return username;}

    public Integer getCustomerId() {return customerId;}
}