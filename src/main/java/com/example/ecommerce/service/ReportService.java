package com.example.ecommerce.service;

import com.example.ecommerce.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportService {

    @Autowired
    private OrderRepository orderRepository;

    public Map<String, Object> getSalesReport() {
        Map<String, Object> report = new HashMap<>();
        report.put("totalOrders", orderRepository.count());
        report.put("totalSales", orderRepository.getTotalSales());
        report.put("paidOrders", orderRepository.countByStatus("PAID"));
        report.put("pendingOrders", orderRepository.countByStatus("PENDING"));
        report.put("shippedOrders", orderRepository.countByStatus("SHIPPED"));
        report.put("deliveredOrders", orderRepository.countByStatus("DELIVERED"));
        report.put("cancelledOrders", orderRepository.countByStatus("CANCELLED"));
        return report;
    }
}
