package com.example.pos.report;

import com.example.pos.product.ProductRepository;
import com.example.pos.report.dto.*;
import com.example.pos.sale.Sale;
import com.example.pos.sale.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;

    // 1. Sales summary (date range)
    public SalesSummaryDTO getSalesSummary(LocalDate from, LocalDate to) {

        List<Sale> sales = saleRepository.findAll().stream()
                .filter(s ->
                        !s.getTimestamp().toLocalDate().isBefore(from) &&
                        !s.getTimestamp().toLocalDate().isAfter(to))
                .toList();

        BigDecimal totalRevenue = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalItems = sales.stream()
                .flatMap(s -> s.getItems().stream())
                .mapToLong(i -> i.getQuantity())
                .sum();

        return SalesSummaryDTO.builder()
                .totalSales((long) sales.size())
                .totalRevenue(totalRevenue)
                .totalItemsSold(totalItems)
                .build();
    }

    // 2. Daily revenue
    public List<DailyRevenueDTO> getDailyRevenue() {

        Map<LocalDate, BigDecimal> dailyTotals = new HashMap<>();

        for (Sale sale : saleRepository.findAll()) {
            LocalDate date = sale.getTimestamp().toLocalDate();
            dailyTotals.put(
                    date,
                    dailyTotals.getOrDefault(date, BigDecimal.ZERO)
                            .add(sale.getTotalAmount())
            );
        }

        return dailyTotals.entrySet().stream()
                .map(e -> DailyRevenueDTO.builder()
                        .date(e.getKey())
                        .total(e.getValue())
                        .build())
                .sorted(Comparator.comparing(DailyRevenueDTO::getDate))
                .toList();
    }

    // 3. Top selling products
    public List<TopProductDTO> getTopProducts(int limit) {

        Map<Long, TopProductDTO> map = new HashMap<>();

        saleRepository.findAll().forEach(sale ->
                sale.getItems().forEach(item -> {
                    map.compute(item.getProduct().getId(), (k, v) -> {
                        if (v == null) {
                            return TopProductDTO.builder()
                                    .productId(k)
                                    .name(item.getProduct().getName())
                                    .quantity((long) item.getQuantity())
                                    .build();
                        }
                        v.setQuantity(v.getQuantity() + item.getQuantity());
                        return v;
                    });
                })
        );

        return map.values().stream()
                .sorted((a, b) -> Long.compare(b.getQuantity(), a.getQuantity()))
                .limit(limit)
                .toList();
    }

    // 4. Low stock alerts
    public List<LowStockDTO> getLowStock(int threshold) {

        return productRepository.findAll().stream()
                .filter(p -> p.getStock() <= threshold)
                .map(p -> LowStockDTO.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .stock(p.getStock())
                        .build())
                .collect(Collectors.toList());
    }
}
