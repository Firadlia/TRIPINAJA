package com.tripinaja.model;

import java.io.Serializable;

public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    // ==========================================
    // INFORMASI PENGGUNA
    // ==========================================

    private int id;
    private String name;
    private String email;
    private String role;
    private String accountType;
    private Integer adminLevel;

    // ==========================================
    // INFORMASI AUTENTIKASI
    // ==========================================

    private String accessToken;
    private String tokenType;
    private long expiresIn;

    // Constructor kosong
    public User() {
    }

    // Constructor profil pengguna
    public User(
            int id,
            String name,
            String email,
            String role,
            String accountType,
            Integer adminLevel) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.accountType = accountType;
        this.adminLevel = adminLevel;
    }

    // ==========================================
    // GETTER DAN SETTER PROFIL
    // ==========================================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public Integer getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(Integer adminLevel) {
        this.adminLevel = adminLevel;
    }

    // ==========================================
    // GETTER DAN SETTER AUTENTIKASI
    // ==========================================

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    // ==========================================
    // VALIDASI ROLE
    // ==========================================

    public boolean isTraveler() {
        return "traveler".equals(role);
    }

    public boolean isAdmin() {
        return "admin".equals(role);
    }

    // ==========================================
    // PEMERIKSAAN TOKEN LOKAL
    // ==========================================

    public boolean hasAccessToken() {

        return accessToken != null
                && accessToken.matches("[a-f0-9]{64}")
                && "Bearer".equalsIgnoreCase(tokenType)
                && expiresIn > 0;
    }

    // ==========================================
    // MENGHAPUS INFORMASI AUTENTIKASI
    // ==========================================

    public void clearAuthentication() {

        accessToken = null;
        tokenType = null;
        expiresIn = 0;
    }
}