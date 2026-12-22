package com.laundrysync.client.view;

import com.laundrysync.client.model.DashboardSummary;
import com.laundrysync.client.model.DashboardSummary.Recent;
import com.laundrysync.client.model.User;
import com.laundrysync.client.network.ApiClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

/**
 * Halaman Dashboard: kartu statistik, grafik, aktivitas terbaru, dan pintasan menu.
 * Data diambil dari Application Tier (GET /api/dashboard/summary) lewat SwingWorker
 * sehingga UI tetap responsif.
 */
public class DashboardPanel extends JPanel {
    private static final Color GREEN = new Color(25, 155, 80);
    private static final Color ORANGE = new Color(230, 155, 20);
    private static final Color PURPLE = new Color(120, 80, 200);
    private static final Locale ID = new Locale("id", "ID");

    private final ApiClient api;
    private final Runnable openUsers, openCustomers;

    private final JLabel greeting = new JLabel();
    private final JLabel status = new JLabel(" ");
    private final StatCard cardUsers = new StatCard("Total Pengguna", Theme.BLUE);
    private final StatCard cardCustomers = new StatCard("Total Pelanggan", GREEN);
    private final StatCard cardNewCustomers = new StatCard("Pelanggan Baru Bulan Ini", ORANGE);
    private final StatCard cardRoles = new StatCard("Admin / Petugas", PURPLE);
    private final BarChart trendChart = new BarChart();
    private final RoleBar roleBar = new RoleBar();
    private final DefaultTableModel customerModel = tableModel("Nama Pelanggan", "No. Telepon", "Terdaftar");
    private final DefaultTableModel userModel = tableModel("Nama Pengguna", "Role", "Dibuat");
    private final javax.swing.Timer autoRefresh;

    public DashboardPanel(ApiClient api, User user, Runnable openUsers, Runnable openCustomers) {
        this.api = api;
        this.openUsers = openUsers;
        this.openCustomers = openCustomers;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        add(buildTop(user), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);

        // Muat data saat pertama tampil, lalu segarkan otomatis tiap 60 detik selama panel terlihat.
        autoRefresh = new javax.swing.Timer(60_000, e -> { if (isShowing()) load(); });
        autoRefresh.start();
        load();
    }

    // ---------- Susunan tampilan ----------

    private JComponent buildTop(User user) {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        greeting.setText("Selamat datang, " + user.nama + "!");
        greeting.setFont(new Font("SansSerif", Font.BOLD, 22));
        greeting.setForeground(Theme.NAVY);
        JLabel date = new JLabel(java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", ID)));
        date.setForeground(Color.GRAY);
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(greeting);
        left.add(Box.createVerticalStrut(3));
        left.add(date);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        status.setForeground(Color.GRAY);
        JButton refresh = Theme.button("Refresh", GREEN);
        refresh.addActionListener(e -> load());
        right.add(status);
        right.add(refresh);

        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private JComponent buildBody() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setOpaque(false);
        cards.add(cardUsers);
        cards.add(cardCustomers);
        cards.add(cardNewCustomers);
        cards.add(cardRoles);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        cards.setAlignmentX(LEFT_ALIGNMENT);

        JPanel charts = new JPanel(new GridLayout(1, 2, 16, 0));
        charts.setOpaque(false);
        charts.add(box("Pelanggan Baru (6 Bulan Terakhir)", trendChart));
        charts.add(box("Komposisi Pengguna & Pintasan", buildRoleAndShortcuts()));
        charts.setPreferredSize(new Dimension(0, 230));
        charts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        charts.setAlignmentX(LEFT_ALIGNMENT);

        JPanel tables = new JPanel(new GridLayout(1, 2, 16, 0));
        tables.setOpaque(false);
        tables.add(box("Pelanggan Terbaru", scrollTable(customerModel)));
        tables.add(box("Pengguna Terbaru", scrollTable(userModel)));
        tables.setAlignmentX(LEFT_ALIGNMENT);

        body.add(cards);
        body.add(Box.createVerticalStrut(16));
        body.add(charts);
        body.add(Box.createVerticalStrut(16));
        body.add(tables);
        return body;
    }

    private JComponent buildRoleAndShortcuts() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        p.add(roleBar, BorderLayout.CENTER);

        JPanel shortcuts = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        shortcuts.setOpaque(false);
        JButton u = Theme.button("Kelola Pengguna", Theme.BLUE);
        JButton c = Theme.button("Kelola Pelanggan", GREEN);
        u.addActionListener(e -> openUsers.run());
        c.addActionListener(e -> openCustomers.run());
        shortcuts.add(u);
        shortcuts.add(c);
        p.add(shortcuts, BorderLayout.SOUTH);
        return p;
    }

    private JPanel box(String title, JComponent content) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 228, 236)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 14));
        t.setForeground(Theme.NAVY);
        p.add(t, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private JScrollPane scrollTable(DefaultTableModel m) {
        JTable t = new JTable(m);
        Theme.styleTable(t);
        t.setRowHeight(30);
        t.setFocusable(false);
        t.setRowSelectionAllowed(false);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(new Color(222, 228, 236)));
        sp.setPreferredSize(new Dimension(0, 200));
        return sp;
    }

    private static DefaultTableModel tableModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    // ---------- Pemuatan data ----------

    /** Ambil ringkasan dari server di background thread, lalu perbarui tampilan di EDT. */
    public void load() {
        status.setText("Memuat data...");
        new SwingWorker<DashboardSummary, Void>() {
            @Override protected DashboardSummary doInBackground() throws Exception {
                return api.dashboardSummary();
            }
            @Override protected void done() {
                try {
                    apply(get());
                    status.setText("Diperbarui " + java.time.LocalTime.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
                } catch (Exception e) {
                    Throwable c = e.getCause() != null ? e.getCause() : e;
                    status.setText("Gagal memuat: " + c.getMessage());
                }
            }
        }.execute();
    }

    private void apply(DashboardSummary s) {
        NumberFormat nf = NumberFormat.getIntegerInstance(ID);
        cardUsers.set(nf.format(s.totalUsers), "akun terdaftar");
        cardCustomers.set(nf.format(s.totalCustomers), "pelanggan aktif");
        cardNewCustomers.set(nf.format(s.newCustomersThisMonth), "terdaftar bulan ini");
        cardRoles.set(s.totalAdmin + " / " + s.totalPetugas, "admin / petugas");

        LinkedHashMap<String, Integer> bars = new LinkedHashMap<>();
        if (s.customerTrend != null) {
            for (Map.Entry<String, Integer> e : s.customerTrend.entrySet()) {
                YearMonth ym = YearMonth.parse(e.getKey());
                bars.put(ym.getMonth().getDisplayName(TextStyle.SHORT, ID), e.getValue());
            }
        }
        trendChart.setData(bars);
        roleBar.setData(s.totalAdmin, s.totalPetugas);
        fill(customerModel, s.recentCustomers);
        fill(userModel, s.recentUsers);
    }

    private void fill(DefaultTableModel m, List<Recent> rows) {
        m.setRowCount(0);
        if (rows == null) return;
        for (Recent r : rows) m.addRow(new Object[]{r.nama, r.keterangan, r.waktu});
    }

    // ---------- Komponen kecil ----------

    /** Kartu statistik dengan strip warna di sisi kiri. */
    private static class StatCard extends JPanel {
        private final Color accent;
        private final JLabel value = new JLabel("-");
        private final JLabel note = new JLabel(" ");

        StatCard(String title, Color accent) {
            this.accent = accent;
            setBackground(Color.WHITE);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(222, 228, 236)),
                    BorderFactory.createEmptyBorder(14, 22, 14, 14)));
            JLabel t = new JLabel(title);
            t.setForeground(Color.GRAY);
            t.setFont(new Font("SansSerif", Font.BOLD, 12));
            value.setFont(new Font("SansSerif", Font.BOLD, 30));
            value.setForeground(Theme.NAVY);
            note.setForeground(Color.GRAY);
            add(t);
            add(Box.createVerticalStrut(4));
            add(value);
            add(note);
        }

        void set(String v, String n) { value.setText(v); note.setText(n); }

        @Override protected void paintChildren(Graphics g) {
            super.paintChildren(g);
            g.setColor(accent);
            g.fillRect(0, 0, 6, getHeight());
        }
    }

    /** Grafik batang sederhana (Java2D), tanpa library tambahan. */
    private static class BarChart extends JPanel {
        private LinkedHashMap<String, Integer> data = new LinkedHashMap<>();

        BarChart() { setOpaque(false); }

        void setData(LinkedHashMap<String, Integer> d) { data = d; repaint(); }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (data.isEmpty()) {
                g.setColor(Color.GRAY);
                g.drawString("Belum ada data", 10, h / 2);
                g.dispose();
                return;
            }
            int max = Math.max(1, Collections.max(data.values()));
            int n = data.size();
            int left = 8, bottom = 24, top = 20;
            int slot = (w - left * 2) / n;
            int barW = Math.min(46, slot - 14);
            int chartH = h - bottom - top;
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            FontMetrics fm = g.getFontMetrics();
            int i = 0;
            for (Map.Entry<String, Integer> e : data.entrySet()) {
                int bh = (int) Math.round(chartH * (e.getValue() / (double) max));
                int x = left + i * slot + (slot - barW) / 2;
                int y = top + chartH - bh;
                g.setColor(Theme.BLUE);
                g.fillRoundRect(x, y, barW, Math.max(bh, 2), 8, 8);
                g.setColor(Theme.TEXT);
                String v = String.valueOf(e.getValue());
                g.drawString(v, x + (barW - fm.stringWidth(v)) / 2, y - 5);
                String l = e.getKey();
                g.drawString(l, x + (barW - fm.stringWidth(l)) / 2, h - 6);
                i++;
            }
            g.setColor(new Color(210, 216, 224));
            g.drawLine(left, top + chartH, w - left, top + chartH);
            g.dispose();
        }
    }

    /** Bar horizontal proporsi Admin vs Petugas. */
    private static class RoleBar extends JPanel {
        private int admin, petugas;

        RoleBar() { setOpaque(false); }

        void setData(int a, int p) { admin = a; petugas = p; repaint(); }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int total = admin + petugas;
            int w = getWidth(), barH = 30, y = 24;
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            if (total == 0) {
                g.setColor(Color.GRAY);
                g.drawString("Belum ada pengguna", 0, y + 20);
                g.dispose();
                return;
            }
            int adminW = (int) Math.round(w * (admin / (double) total));
            g.setColor(new Color(235, 239, 245));
            g.fillRoundRect(0, y, w, barH, 12, 12);
            g.setClip(new java.awt.geom.RoundRectangle2D.Float(0, y, w, barH, 12, 12));
            g.setColor(Theme.NAVY);
            g.fillRect(0, y, adminW, barH);
            g.setColor(PURPLE);
            g.fillRect(adminW, y, w - adminW, barH);
            g.setClip(null);

            int ly = y + barH + 28;
            g.setColor(Theme.NAVY);
            g.fillRect(0, ly - 11, 12, 12);
            g.setColor(Theme.TEXT);
            g.drawString("Admin: " + admin + " (" + Math.round(100.0 * admin / total) + "%)", 20, ly);
            g.setColor(PURPLE);
            g.fillRect(190, ly - 11, 12, 12);
            g.setColor(Theme.TEXT);
            g.drawString("Petugas: " + petugas + " (" + Math.round(100.0 * petugas / total) + "%)", 210, ly);
            g.dispose();
        }
    }
}
