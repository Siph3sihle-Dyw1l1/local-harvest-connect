package com.localharvestconnect.ejbs;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.OrderRepository;
import com.localharvestconnect.repositories.ProduceRepository;
import com.localharvestconnect.repositories.UserRepository;
import com.localharvestconnect.repositories.ReportRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Transactional(readOnly = true)
public class ReportEJB {

    private final OrderRepository orderRepository;
    private final ProduceRepository produceRepository;
    private final UserRepository userRepository;
    private final ReportRepository reportRepository;

    public ReportEJB(OrderRepository o, ProduceRepository p,
            UserRepository u, ReportRepository r) {
        this.orderRepository = o;
        this.produceRepository = p;
        this.userRepository = u;
        this.reportRepository = r;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllOrders();
    }

    public List<Produce> getAllActiveListings() {
        return produceRepository.findAllActive();
    }

    public List<User> getVerifiedFarmers() {
        return userRepository.findVerifiedFarmers();
    }

    public List<User> getPendingFarmers() {
        return userRepository.findUnverifiedFarmers();
    }

    public long countPendingVerifications() {
        return userRepository.countPendingVerifications();
    }

    public long countTotalOrders() {
        return orderRepository.countAllOrders();
    }

    public long countFarmers() {
        return userRepository.countByRole(User.Role.FARMER);
    }

    public long countActiveFarmers() {
        return userRepository.findVerifiedFarmers().size();
    }

    public long countRejected() {
        return userRepository.countRejectedFarmers();
    }

    public long countBuyers() {
        return userRepository.countByRole(User.Role.BUYER);
    }

    /**
     * Report 1: Orders filtered by status and date range
     *
     * @param status
     * @param from
     * @param to
     * @return
     */
    public List<Order> getOrdersByStatusAndDate(String status, LocalDateTime from, LocalDateTime to) {
        if (status == null || status.equals("ALL")) {
            return orderRepository.findByDateRange(from, to);
        }
        try {
            Order.OrderStatus s = Order.OrderStatus.valueOf(status.toUpperCase());
            return orderRepository.findByStatusAndDateRange(s, from, to);
        } catch (IllegalArgumentException e) {
            return orderRepository.findByDateRange(from, to);
        }
    }

    /**
     * Report 2: Produce filtered by category and province
     *
     * @param category
     * @param province
     * @return
     */
    public List<Produce> getProduceByFilter(String category, String province) {
        List<Produce> all = produceRepository.findAllActive();
        return all.stream()
                .filter(p -> category == null || category.isBlank() || category.equals("ALL")
                || category.equalsIgnoreCase(p.getCategory()))
                .filter(p -> province == null || province.isBlank() || province.equals("ALL")
                || (p.getLocation() != null && p.getLocation().toLowerCase().contains(province.toLowerCase())))
                .collect(Collectors.toList());
    }

    /**
     * Report 3: Farmers filtered by verified status and province
     *
     * @param verifiedOnly
     * @param province
     * @return
     */
    public List<User> getFarmerReport(boolean verifiedOnly, String province) {
        List<User> farmers = userRepository.findByRole(User.Role.FARMER);
        return farmers.stream()
                .filter(f -> !verifiedOnly || f.isVerified()) // <--- FIX: Actually filters verified farmers
                .filter(f -> province == null || province.isBlank() || province.equals("ALL")
                || (f.getProvince() != null && f.getProvince().equalsIgnoreCase(province)))
                .collect(Collectors.toList());
    }

    /**
     * Report 4: Most recent N orders for summary
     *
     * @param limit
     * @return
     */
    public List<Order> getRecentOrders(int limit) {
        return orderRepository.findAllOrders().stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * Report 4: Top N produce by order count
     *
     * @param limit
     * @return
     */
    public List<Produce> getTopProduceByOrders(int limit) {
        Map<Produce, Long> orderCounts = orderRepository.findAllOrders().stream()
                .filter(o -> o.getProduce() != null)
                .collect(Collectors.groupingBy(Order::getProduce, Collectors.counting()));
        return orderCounts.entrySet().stream()
                .sorted(Map.Entry.<Produce, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    @Transactional
    public com.localharvestconnect.models.Report saveReport(
            String type, User generatedBy, String summary) {
        com.localharvestconnect.models.Report r = new com.localharvestconnect.models.Report();
        r.setReportType(type);
        r.setGeneratedBy(generatedBy);
        r.setSummary(summary);
        return reportRepository.save(r);
    }
}
