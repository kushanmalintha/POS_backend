package com.example.pos.sale;

import com.example.pos.product.Product;
import com.example.pos.product.ProductRepository;
import com.example.pos.sale.dto.SaleItemResponseDTO;
import com.example.pos.sale.dto.SaleResponseDTO;
import com.example.pos.user.User;
import com.example.pos.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // Create sale
    public SaleResponseDTO createSale(CreateSaleRequest request, String cashierUsername) {

        User cashier = userRepository.findByUsername(cashierUsername)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cashier not found"));

        BigDecimal total = BigDecimal.ZERO;
        List<SaleItem> saleItems = new ArrayList<>();

        for (CreateSaleItemRequest itemReq : request.getItems()) {

            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() ->
                            new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                    "Product not found with ID: " + itemReq.getProductId()));

            if (product.getStock() < itemReq.getQuantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Insufficient stock for " + product.getName());
            }

            product.setStock(product.getStock() - itemReq.getQuantity());
            productRepository.save(product);

            BigDecimal lineTotal =
                    product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));

            total = total.add(lineTotal);

            saleItems.add(
                    SaleItem.builder()
                            .product(product)
                            .quantity(itemReq.getQuantity())
                            .priceAtSale(lineTotal)
                            .build()
            );
        }

        Sale sale = Sale.builder()
                .cashier(cashier)
                .timestamp(LocalDateTime.now())
                .totalAmount(total)
                .items(saleItems)
                .build();

        saleItems.forEach(item -> item.setSale(sale));

        Sale savedSale = saleRepository.save(sale);
        return mapToResponse(savedSale);
    }

    public List<SaleResponseDTO> getAllSales() {
        return saleRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<SaleResponseDTO> getSalesByCashier(String username) {
        return saleRepository.findAll().stream()
                .filter(s -> s.getCashier().getUsername().equals(username))
                .map(this::mapToResponse)
                .toList();
    }

    public SaleResponseDTO getSaleById(Long id) {
        return saleRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Sale not found"));
    }

    // Mapper
    private SaleResponseDTO mapToResponse(Sale sale) {

        return SaleResponseDTO.builder()
                .id(sale.getId())
                .timestamp(sale.getTimestamp())
                .totalAmount(sale.getTotalAmount())
                .cashierUsername(sale.getCashier().getUsername())
                .items(
                        sale.getItems().stream()
                                .map(item ->
                                        SaleItemResponseDTO.builder()
                                                .productId(item.getProduct().getId())
                                                .productName(item.getProduct().getName())
                                                .quantity(item.getQuantity())
                                                .unitPrice(item.getProduct().getPrice())
                                                .lineTotal(item.getPriceAtSale())
                                                .build()
                                ).toList()
                )
                .build();
    }
}
