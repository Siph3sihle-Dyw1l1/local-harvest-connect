package com.localharvestconnect.ejbs;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.Report;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.OrderRepository;
import com.localharvestconnect.repositories.ProduceRepository;
import com.localharvestconnect.repositories.ReportRepository;
import com.localharvestconnect.repositories.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ReportEJB — Generates market and procurement reports for Admins.
 * Queries multiple repositories and assembles summary data
 * for the admin reports.jsp view.
 */
@Component
@Transactional(readOnly = true)
public class ReportEJB {

    private final OrderRepository   orderRepository;
    private final ProduceRepository produceRepository;
    private final UserRepository    userRepository;
    private final ReportRepository  reportRepository;

    public ReportEJB(OrderRepository orderRepository,
                     ProduceRepository produceRepository,
                     UserRepository userRepository,
                     ReportRepository reportRepository) {
        this.orderRepository   = orderRepository;
        this.produceRepository = produceRepository;
        this.userRepository    = userRepository;
        this.reportRepository  = reportRepository;
    }

    /** All orders (for admin order log table) */
    public List<Order> getAllOrders() {
        return orderRepository.findAllOrders();
    }

    /** All active produce listings (for market supply report) */
    public List<Produce> getAllActiveListings() {
        return produceRepository.findAllActive();
    }

    /** All verified farmers (for farmer directory report) */
    public List<User> getVerifiedFarmers() {
        return userRepository.findVerifiedFarmers();
    }

    /** All pending farmer verifications */
    public List<User> getPendingFarmers() {
        return userRepository.findUnverifiedFarmers();
    }

    /** Count stats for admin dashboard KPI cards */
    public long countPendingVerifications() { return userRepository.countPendingVerifications(); }
    public long countTotalOrders()          { return orderRepository.countAllOrders(); }
    public long countActiveFarmers()        { return userRepository.findVerifiedFarmers().size(); }

    /**
     * Save a report record — called when admin clicks "Export CSV".
     * Switches to write transaction.
     */
    @Transactional
    public Report saveReport(String type, User generatedBy, String summary) {
        Report r = new Report();
        r.setReportType(type);
        r.setGeneratedBy(generatedBy);
        r.setSummary(summary);
        return reportRepository.save(r);
    }
}
