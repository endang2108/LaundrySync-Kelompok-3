package com.laundrysync.server.model;

public class Customer {
    public int idPelanggan;
    public String nama;
    public String noTelepon;
    public String alamat;

    public Customer() {}
    public Customer(int idPelanggan, String nama, String noTelepon, String alamat) {
        this.idPelanggan=idPelanggan; this.nama=nama; this.noTelepon=noTelepon; this.alamat=alamat;
    }
}
