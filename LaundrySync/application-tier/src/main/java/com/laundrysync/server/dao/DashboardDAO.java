package com.laundrysync.server.dao;

import com.laundrysync.server.config.Database;
import com.laundrysync.server.model.DashboardSummary;
import com.laundrysync.server.model.DashboardSummary.Recent;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DashboardDAO {
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", new Locale("id", "ID"));

    public DashboardSummary summary() throws SQLException {
        DashboardSummary s = new DashboardSummary();
        try (Connection c = Database.getConnection()) {
            loadUserCounts(c, s);
            loadCustomerCounts(c, s);
            loadCustomerTrend(c, s);
            s.recentCustomers = recent(c,
                    "SELECT nama, no_telepon AS ket, created_at FROM pelanggan ORDER BY created_at DESC, id_pelanggan DESC LIMIT 5");
            s.recentUsers = recent(c,
                    "SELECT nama, role AS ket, created_at FROM users ORDER BY created_at DESC, id_user DESC LIMIT 5");
        }
        return s;
    }

    private void loadUserCounts(Connection c, DashboardSummary s) throws SQLException {
        String sql = "SELECT COUNT(*) AS total, " +
                "COALESCE(SUM(role='ADMIN'),0) AS admin, " +
                "COALESCE(SUM(role='PETUGAS'),0) AS petugas FROM users";
        try (Statement st = c.createStatement(); ResultSet r = st.executeQuery(sql)) {
            if (r.next()) {
                s.totalUsers = r.getInt("total");
                s.totalAdmin = r.getInt("admin");
                s.totalPetugas = r.getInt("petugas");
            }
        }
    }

    private void loadCustomerCounts(Connection c, DashboardSummary s) throws SQLException {
        String sql = "SELECT COUNT(*) AS total, " +
                "COALESCE(SUM(YEAR(created_at)=YEAR(CURDATE()) AND MONTH(created_at)=MONTH(CURDATE())),0) AS bulan_ini " +
                "FROM pelanggan";
        try (Statement st = c.createStatement(); ResultSet r = st.executeQuery(sql)) {
            if (r.next()) {
                s.totalCustomers = r.getInt("total");
                s.newCustomersThisMonth = r.getInt("bulan_ini");
            }
        }
    }

    /** Pelanggan baru per bulan selama 6 bulan terakhir; bulan tanpa data diisi 0. */
    private void loadCustomerTrend(Connection c, DashboardSummary s) throws SQLException {
        Map<String, Integer> trend = new LinkedHashMap<>();
        YearMonth now = YearMonth.now();
        for (int i = 5; i >= 0; i--) trend.put(now.minusMonths(i).toString(), 0);
        String sql = "SELECT DATE_FORMAT(created_at,'%Y-%m') AS ym, COUNT(*) AS jml FROM pelanggan " +
                "WHERE created_at >= ? GROUP BY ym";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setTimestamp(1, Timestamp.valueOf(now.minusMonths(5).atDay(1).atStartOfDay()));
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    String ym = r.getString("ym");
                    if (trend.containsKey(ym)) trend.put(ym, r.getInt("jml"));
                }
            }
        }
        s.customerTrend = trend;
    }

    private List<Recent> recent(Connection c, String sql) throws SQLException {
        List<Recent> out = new ArrayList<>();
        try (Statement st = c.createStatement(); ResultSet r = st.executeQuery(sql)) {
            while (r.next()) {
                Timestamp t = r.getTimestamp("created_at");
                LocalDateTime ldt = t == null ? null : t.toLocalDateTime();
                out.add(new Recent(r.getString("nama"), r.getString("ket"), ldt == null ? "-" : ldt.format(WAKTU)));
            }
        }
        return out;
    }
}
