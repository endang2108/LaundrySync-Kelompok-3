package com.laundrysync.client.model;
public class User {
    public int idUser;
    public String nama, username, role, noTelepon;
    @Override public String toString(){return nama+" ("+role+")";}
}
