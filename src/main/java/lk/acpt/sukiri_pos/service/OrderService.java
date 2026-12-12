package lk.acpt.sukiri_pos.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;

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

/** Order lifecycle (spec §3.6 to §3.8). */
public interface OrderService {

    OrderResponse create(CreateOrderRequest request);

    PageResponse<OrderSummaryResponse> search(LocalDate from, LocalDate to, OrderStatus status, OrderType type,
            Long cashierId, String phone, String orderNo, Pageable pageable);

    List<OrderSummaryResponse> openOrders();

    OrderResponse getById(Long id);

    OrderResponse updateDetails(Long id, UpdateOrderRequest request);

    OrderResponse addItem(Long orderId, AddOrderItemRequest request);

    OrderResponse updateItem(Long orderId, Long lineId, UpdateOrderItemRequest request);

    OrderResponse removeItem(Long orderId, Long lineId, RemoveOrderItemRequest request);

    OrderResponse setLineDiscount(Long orderId, Long lineId, DiscountRequest request);

    OrderResponse setOrderDiscount(Long orderId, DiscountRequest request);

    KotResponse sendToKitchen(Long orderId);

    KotResponse getKot(Long orderId, int batchNo);

    BillResponse pay(Long orderId, PaymentRequest request);

    BillResponse getBill(Long orderId);

    OrderResponse cancel(Long orderId, CancelOrderRequest request);

    OrderResponse voidOrder(Long orderId, CancelOrderRequest request);
}
