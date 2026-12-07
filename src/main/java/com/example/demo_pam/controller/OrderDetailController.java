package com.example.demo_pam.controller;

import com.example.demo_pam.dto.request.OrderDetailUpdateRequest;
import com.example.demo_pam.dto.response.OrderDetailResponse;
import com.example.demo_pam.service.OrderDetailService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/order-details")
// Solo el personal de operación puede modificar detalles de pedidos
@PreAuthorize("hasAnyAuthority('CAJA', 'WAITER', 'ADMIN')")
public class OrderDetailController {

    private final OrderDetailService orderDetailService;

    public OrderDetailController(OrderDetailService orderDetailService) {
        this.orderDetailService = orderDetailService;
    }

    @PutMapping("/{id}")
    // Valida el plato y la cantidad enviados en el cuerpo
    public OrderDetailResponse update(@PathVariable UUID id,
                                      @Valid @RequestBody OrderDetailUpdateRequest request) {
        return orderDetailService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        orderDetailService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/increase")
    public OrderDetailResponse increaseQuantity(@PathVariable UUID id) {
        return orderDetailService.increaseQuantity(id);
    }

    @PatchMapping("/{id}/decrease")
    public OrderDetailResponse decreaseQuantity(@PathVariable UUID id) {
        return orderDetailService.decreaseQuantity(id);
    }
}
