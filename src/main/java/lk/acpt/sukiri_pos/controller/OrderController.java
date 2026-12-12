package lk.acpt.sukiri_pos.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lk.acpt.sukiri_pos.dto.common.PageResponse;
import lk.acpt.sukiri_pos.dto.request.AddOrderItemRequest;
import lk.acpt.sukiri_pos.dto.request.CancelOrderRequest;
import lk.acpt.sukiri_pos.dto.request.CreateOrderRequest;
import lk.acpt.sukiri_pos.dto.request.DiscountRequest;
import lk.acpt.sukiri_pos.dto.request.PaymentRequest;
import lk.acpt.sukiri_pos.dto.request.RemoveOrderItemRequest;
import lk.acpt.sukiri_pos.dto.request.UpdateOrderItemRequest;
import lk.acpt.sukiri_pos.dto.request.UpdateOrderRequest;
import lk.acpt.sukiri_pos.dto.response.BillResponse;
import lk.acpt.sukiri_pos.dto.response.KotResponse;
import lk.acpt.sukiri_pos.dto.response.OrderResponse;
import lk.acpt.sukiri_pos.dto.response.OrderSummaryResponse;
import lk.acpt.sukiri_pos.entity.enums.OrderStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderType;
import lk.acpt.sukiri_pos.service.OrderService;
import lombok.RequiredArgsConstructor;

/**
 * Orders are open to cashiers and admins. Restricted actions (cancel, void, removing sent items,
 * large discounts) are guarded inside the service by admin approval.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(request);
    }

    @GetMapping
    public PageResponse<OrderSummaryResponse> search(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) OrderType type,
            @RequestParam(required = false) Long cashierId,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String orderNo,
            @PageableDefault(size = 20) Pageable pageable) {
        return orderService.search(from, to, status, type, cashierId, phone, orderNo, pageable);
    }

    @GetMapping("/open")
    public List<OrderSummaryResponse> openOrders() {
        return orderService.openOrders();
    }

    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable Long id) {
        return orderService.getById(id);
    }

    @PutMapping("/{id}")
    public OrderResponse updateDetails(@PathVariable Long id, @Valid @RequestBody UpdateOrderRequest request) {
        return orderService.updateDetails(id, request);
    }

    @PostMapping("/{id}/items")
    public OrderResponse addItem(@PathVariable Long id, @Valid @RequestBody AddOrderItemRequest request) {
        return orderService.addItem(id, request);
    }

    @PutMapping("/{id}/items/{lineId}")
    public OrderResponse updateItem(@PathVariable Long id, @PathVariable Long lineId,
            @Valid @RequestBody UpdateOrderItemRequest request) {
        return orderService.updateItem(id, lineId, request);
    }

    @DeleteMapping("/{id}/items/{lineId}")
    public OrderResponse removeItem(@PathVariable Long id, @PathVariable Long lineId,
            @Valid @RequestBody(required = false) RemoveOrderItemRequest request) {
        return orderService.removeItem(id, lineId, request);
    }

    @PutMapping("/{id}/items/{lineId}/discount")
    public OrderResponse setLineDiscount(@PathVariable Long id, @PathVariable Long lineId,
            @Valid @RequestBody DiscountRequest request) {
        return orderService.setLineDiscount(id, lineId, request);
    }

    @PutMapping("/{id}/discount")
    public OrderResponse setOrderDiscount(@PathVariable Long id, @Valid @RequestBody DiscountRequest request) {
        return orderService.setOrderDiscount(id, request);
    }

    @PostMapping("/{id}/send-to-kitchen")
    public KotResponse sendToKitchen(@PathVariable Long id) {
        return orderService.sendToKitchen(id);
    }

    @GetMapping("/{id}/kot/{batchNo}")
    public KotResponse getKot(@PathVariable Long id, @PathVariable int batchNo) {
        return orderService.getKot(id, batchNo);
    }

    @PostMapping("/{id}/pay")
    public BillResponse pay(@PathVariable Long id, @Valid @RequestBody PaymentRequest request) {
        return orderService.pay(id, request);
    }

    @GetMapping("/{id}/bill")
    public BillResponse getBill(@PathVariable Long id) {
        return orderService.getBill(id);
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id, @Valid @RequestBody CancelOrderRequest request) {
        return orderService.cancel(id, request);
    }

    @PostMapping("/{id}/void")
    public OrderResponse voidOrder(@PathVariable Long id, @Valid @RequestBody CancelOrderRequest request) {
        return orderService.voidOrder(id, request);
    }
}
