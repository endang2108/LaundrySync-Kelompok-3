package com.laundrysync.server.model;

public class User {
    public int idUser;
    public String nama;
    public String username;
    public String role;
    public String noTelepon;

    public User() {}
    public User(int idUser, String nama, String username, String role, String noTelepon) {
        this.idUser=idUser; this.nama=nama; this.username=username; this.role=role; this.noTelepon=noTelepon;
    }
}
