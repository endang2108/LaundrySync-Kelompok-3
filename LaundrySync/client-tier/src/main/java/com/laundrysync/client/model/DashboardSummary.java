package com.laundrysync.client.model;

import java.util.*;

public class DashboardSummary {
    public int totalUsers, totalAdmin, totalPetugas, totalCustomers, newCustomersThisMonth;
    public Map<String, Integer> customerTrend = new LinkedHashMap<>();
    public List<Recent> recentCustomers = new ArrayList<>();
    public List<Recent> recentUsers = new ArrayList<>();

    public static class Recent {
        public String nama, keterangan, waktu;
    }
}
