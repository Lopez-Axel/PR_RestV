package com.example.demo_pam.service;

import com.example.demo_pam.dto.request.OrderDetailUpdateRequest;
import com.example.demo_pam.dto.response.OrderDetailResponse;
import com.example.demo_pam.dto.response.OrderResponse;
import com.example.demo_pam.entity.Dish;
import com.example.demo_pam.entity.MenuDish;
import com.example.demo_pam.entity.Order;
import com.example.demo_pam.entity.OrderDetail;
import com.example.demo_pam.entity.OrderStatus;
import com.example.demo_pam.exception.InvalidOrderException;
import com.example.demo_pam.exception.ResourceNotFoundException;
import com.example.demo_pam.repository.OrderDetailRepository;
import com.example.demo_pam.repository.PaymentDetailRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
// Mantiene atómicas las modificaciones y la eliminación física del detalle
@Transactional
public class OrderDetailService {

    private final OrderDetailRepository orderDetailRepository;
    private final PaymentDetailRepository paymentDetailRepository;
    private final MenuDishService menuDishService;
    private final OrderStatusSseService orderStatusSseService;

    private final CajaService cajaService;

    public OrderDetailService(CajaService cajaService,
                              OrderDetailRepository orderDetailRepository,
                              PaymentDetailRepository paymentDetailRepository,
                              MenuDishService menuDishService,
                              OrderStatusSseService orderStatusSseService) {
        this.cajaService = cajaService;
        this.orderDetailRepository = orderDetailRepository;
        this.paymentDetailRepository = paymentDetailRepository;
        this.menuDishService = menuDishService;
        this.orderStatusSseService = orderStatusSseService;
    }

    public OrderDetailResponse update(UUID detailId, OrderDetailUpdateRequest request) {
        cajaService.requireOpenForOperation();
        if (request == null || request.dishId() == null) {
            throw new InvalidOrderException("El plato es obligatorio");
        }
        validateQuantity(request.quantity());

        OrderDetail detail = getEditableDetail(detailId);
        if (request.dishId().equals(detail.getDish().getId())) {
            throw new InvalidOrderException("El plato nuevo debe ser diferente al actual");
        }

        MenuDish menuDish = menuDishService.findDishInActiveMenu(request.dishId());
        Dish dish = menuDish.getDish();
        BigDecimal unitPrice = dish.getSellingPrice();
        if (unitPrice == null) {
            throw new InvalidOrderException("El plato " + dish.getName() + " no tiene precio de venta");
        }

        detail.setDish(dish);
        detail.setQuantity(request.quantity());
        detail.setUnitPrice(unitPrice);
        recalculateSubtotal(detail);
        return saveAndPublish(detail);
    }

    public void delete(UUID detailId) {
        cajaService.requireOpenForOperation();
        OrderDetail detail = getEditableDetail(detailId);
        Order order = detail.getOrder();
        order.getOrderDetails().remove(detail);
        orderStatusSseService.broadcast(OrderResponse.from(order));
    }

    public OrderDetailResponse increaseQuantity(UUID detailId) {
        cajaService.requireOpenForOperation();
        return adjustQuantity(detailId, true);
    }

    public OrderDetailResponse decreaseQuantity(UUID detailId) {
        cajaService.requireOpenForOperation();
        return adjustQuantity(detailId, false);
    }

    private OrderDetailResponse adjustQuantity(UUID detailId, boolean increase) {
        OrderDetail detail = getEditableDetail(detailId);
        Long currentQuantity = detail.getQuantity();
        validateQuantity(currentQuantity);

        if (increase) {
            if (currentQuantity == Long.MAX_VALUE) {
                throw new InvalidOrderException("La cantidad alcanzó el máximo permitido");
            }
            detail.setQuantity(currentQuantity + 1);
        } else {
            if (currentQuantity <= 1) {
                throw new InvalidOrderException("La cantidad no puede ser menor a uno");
            }
            detail.setQuantity(currentQuantity - 1);
        }

        recalculateSubtotal(detail);
        return saveAndPublish(detail);
    }

    private OrderDetail getEditableDetail(UUID detailId) {
        OrderDetail detail = orderDetailRepository.findById(detailId)
                .orElseThrow(() -> new ResourceNotFoundException("Detalle de pedido no encontrado: " + detailId));
        OrderStatus.OrderStatusName status = detail.getOrder().getOrderStatus().getName();
        if (status == OrderStatus.OrderStatusName.CLOSED || status == OrderStatus.OrderStatusName.CANCELLED) {
            throw new InvalidOrderException("El pedido está " + status + " y no acepta cambios");
        }
        if (!paymentDetailRepository.findByOrderDetailId(detailId).isEmpty()) {
            throw new InvalidOrderException("No se puede modificar un detalle asociado a un pago");
        }
        return detail;
    }

    private void validateQuantity(Long quantity) {
        if (quantity == null || quantity < 1) {
            throw new InvalidOrderException("La cantidad debe ser mayor a cero");
        }
    }

    private void recalculateSubtotal(OrderDetail detail) {
        detail.setSubtotal(detail.getUnitPrice()
                .multiply(BigDecimal.valueOf(detail.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP));
    }

    private OrderDetailResponse saveAndPublish(OrderDetail detail) {
        OrderDetail saved = orderDetailRepository.save(detail);
        orderStatusSseService.broadcast(OrderResponse.from(saved.getOrder()));
        return OrderDetailResponse.from(saved);
    }
}
