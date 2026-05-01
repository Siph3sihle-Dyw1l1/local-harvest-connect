package com.localharvestconnect.services;

import com.localharvestconnect.ejbs.ReportEJB;
import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.Report;
import com.localharvestconnect.models.User;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ReportService — Orchestration layer between ReportController and ReportEJB.
 * Assembles all data needed by the admin reports.jsp page.
 */
@Service
public class ReportService {

    private final ReportEJB reportEJB;

    public ReportService(ReportEJB reportEJB) {
        this.reportEJB = reportEJB;
    }

    public List<Order>   getAllOrders()          { return reportEJB.getAllOrders(); }
    public List<Produce> getAllActiveListings()   { return reportEJB.getAllActiveListings(); }
    public List<User>    getVerifiedFarmers()    { return reportEJB.getVerifiedFarmers(); }
    public List<User>    getPendingFarmers()     { return reportEJB.getPendingFarmers(); }
    public long          countPending()          { return reportEJB.countPendingVerifications(); }
    public long          countOrders()           { return reportEJB.countTotalOrders(); }
    public long          countActiveFarmers()    { return reportEJB.countActiveFarmers(); }

    public Report saveReport(String type, User admin, String summary) {
        return reportEJB.saveReport(type, admin, summary);
    }
}
