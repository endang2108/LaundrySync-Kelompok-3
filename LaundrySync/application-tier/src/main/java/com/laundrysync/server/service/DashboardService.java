package com.laundrysync.server.service;

import com.laundrysync.server.dao.DashboardDAO;
import com.laundrysync.server.model.DashboardSummary;
import java.sql.SQLException;

public class DashboardService {
    private final DashboardDAO dao = new DashboardDAO();
    public DashboardSummary summary() throws SQLException { return dao.summary(); }
}
