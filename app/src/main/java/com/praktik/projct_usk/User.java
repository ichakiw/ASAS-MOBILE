package com.praktik.projct_usk;

public class User {
    private int id;
    private String username;
    private String nama;
    private String password;
    private String nomorTelepon;

    public User() {
    }

    public User(int id, String username, String nama, String password, String nomorTelepon) {
        this.id = id;
        this.username = username;
        this.nama = nama;
        this.password = password;
        this.nomorTelepon = nomorTelepon;
    }

    public User(String username, String nama, String password, String nomorTelepon) {
        this.username = username;
        this.nama = nama;
        this.password = password;
        this.nomorTelepon = nomorTelepon;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNomorTelepon() {
        return nomorTelepon;
    }

    public void setNomorTelepon(String nomorTelepon) {
        this.nomorTelepon = nomorTelepon;
    }
}
