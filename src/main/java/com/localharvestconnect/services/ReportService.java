package com.localharvestconnect.services;

import com.localharvestconnect.ejbs.ReportEJB;
import com.localharvestconnect.models.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {

    private final ReportEJB reportEJB;

    public ReportService(ReportEJB reportEJB) { this.reportEJB = reportEJB; }

    public List<Order>   getAllOrders()                    { return reportEJB.getAllOrders(); }
    public List<Produce> getAllActiveListings()            { return reportEJB.getAllActiveListings(); }
    public List<User>    getVerifiedFarmers()             { return reportEJB.getVerifiedFarmers(); }
    public List<User>    getPendingFarmers()              { return reportEJB.getPendingFarmers(); }
    public long          countPending()                   { return reportEJB.countPendingVerifications(); }
    public long          countOrders()                    { return reportEJB.countTotalOrders(); }
    public long          countFarmers()                   { return reportEJB.countFarmers(); }
    public long          countActiveFarmers()             { return reportEJB.countActiveFarmers(); }
    public long          countRejected()                  { return reportEJB.countRejected(); }
    public long          countBuyers()                    { return reportEJB.countBuyers(); }

    public List<Order>   getOrdersByStatusAndDate(String status, LocalDateTime from, LocalDateTime to)
                                                          { return reportEJB.getOrdersByStatusAndDate(status, from, to); }
    public List<Produce> getProduceByFilter(String cat, String prov)
                                                          { return reportEJB.getProduceByFilter(cat, prov); }
    public List<User>    getFarmerReport(boolean verOnly, String prov)
                                                          { return reportEJB.getFarmerReport(verOnly, prov); }
    public List<Order>   getRecentOrders(int limit)       { return reportEJB.getRecentOrders(limit); }
    public List<Produce> getTopProduceByOrders(int limit) { return reportEJB.getTopProduceByOrders(limit); }

    public Report saveReport(String type, User admin, String summary)
                                                          { return reportEJB.saveReport(type, admin, summary); }
}
