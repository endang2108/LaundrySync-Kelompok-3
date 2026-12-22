package com.laundrysync.server.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Data ringkasan untuk halaman Dashboard (Modul 1 Pengguna dan Modul 2 Pelanggan). */
public class DashboardSummary {
    public int totalUsers;
    public int totalAdmin;
    public int totalPetugas;
    public int totalCustomers;
    public int newCustomersThisMonth;
    /** Kunci "yyyy-MM", nilai jumlah pelanggan baru pada bulan tersebut (6 bulan terakhir, berurutan). */
    public Map<String, Integer> customerTrend = new LinkedHashMap<>();
    public List<Recent> recentCustomers = new ArrayList<>();
    public List<Recent> recentUsers = new ArrayList<>();

    public static class Recent {
        public String nama;
        public String keterangan;
        public String waktu;

        public Recent() {}
        public Recent(String nama, String keterangan, String waktu) {
            this.nama = nama; this.keterangan = keterangan; this.waktu = waktu;
        }
    }
}
