package lk.acpt.sukiri_pos.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import lk.acpt.sukiri_pos.dto.response.SettingsResponse;
import lk.acpt.sukiri_pos.entity.Customer;
import lk.acpt.sukiri_pos.entity.ItemSize;
import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.OrderItem;
import lk.acpt.sukiri_pos.entity.Payment;
import lk.acpt.sukiri_pos.entity.RestaurantTable;
import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.entity.enums.DiscountReason;
import lk.acpt.sukiri_pos.entity.enums.DiscountType;
import lk.acpt.sukiri_pos.entity.enums.OrderItemStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderType;
import lk.acpt.sukiri_pos.entity.enums.PaymentMethod;
import lk.acpt.sukiri_pos.exception.BusinessValidationException;
import lk.acpt.sukiri_pos.exception.InvalidOrderStateException;
import lk.acpt.sukiri_pos.exception.ResourceNotFoundException;
import lk.acpt.sukiri_pos.mapper.OrderMapper;
import lk.acpt.sukiri_pos.repository.CustomerRepository;
import lk.acpt.sukiri_pos.repository.ItemSizeRepository;
import lk.acpt.sukiri_pos.repository.OrderRepository;
import lk.acpt.sukiri_pos.repository.PaymentRepository;
import lk.acpt.sukiri_pos.repository.RestaurantTableRepository;
import lk.acpt.sukiri_pos.service.AdminApprovalService;
import lk.acpt.sukiri_pos.service.OrderNumberService;
import lk.acpt.sukiri_pos.service.OrderService;
import lk.acpt.sukiri_pos.service.PricingService;
import lk.acpt.sukiri_pos.service.SettingsService;
import lk.acpt.sukiri_pos.service.StockService;
import lk.acpt.sukiri_pos.service.UserService;
import lk.acpt.sukiri_pos.util.MoneyUtils;
import lk.acpt.sukiri_pos.util.RecipeCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final ItemSizeRepository itemSizeRepository;
    private final PaymentRepository paymentRepository;
    private final OrderNumberService orderNumberService;
    private final PricingService pricingService;
    private final StockService stockService;
    private final SettingsService settingsService;
    private final AdminApprovalService approvalService;
    private final UserService userService;
    private final OrderMapper orderMapper;

    // =====================================================================
    // Create / read
    // =====================================================================

    @Override
    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        String orderNo = orderNumberService.nextOrderNumber();
        SettingsResponse settings = settingsService.getSettings();
        User user = userService.currentUserEntity();

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setOrderType(request.orderType());
        order.setStatus(OrderStatus.OPEN);
        order.setCreatedBy(user);
        order.setVatPercent(settings.vatEnabled() ? settings.vatPercent() : BigDecimal.ZERO);
        order.setServiceChargePercent(request.orderType() == OrderType.DINE_IN
                ? settings.serviceChargePercent() : BigDecimal.ZERO);
        if (request.customerId() != null) {
            order.setCustomer(findCustomer(request.customerId()));
        }
        switch (request.orderType()) {
            case DINE_IN -> order.setTable(requireFreeTable(request.tableId(), null));
            case TAKEAWAY -> { /* nothing extra */ }
            case DELIVERY -> {
                applyDelivery(order, request.deliveryAddress(),
                        request.deliveryFee() != null ? request.deliveryFee() : settings.defaultDeliveryFee());
            }
        }
        pricingService.recalculate(order);
        orderRepository.save(order);
        log.info("Order {} created ({}) by {}", orderNo, order.getOrderType(), user.getUsername());
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> search(LocalDate from, LocalDate to, OrderStatus status, OrderType type,
            Long cashierId, String phone, String orderNo, Pageable pageable) {
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(7) : from;
        if (start.isAfter(end)) {
            throw BusinessValidationException.field("from", "'From' date must be on or before 'To' date");
        }
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.of(orderRepository.search(start.atStartOfDay(), end.plusDays(1).atStartOfDay(), status,
                type, cashierId, blankToNull(phone), blankToNull(orderNo), sorted), orderMapper::toSummary);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> openOrders() {
        return orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.OPEN).stream()
                .map(orderMapper::toSummary).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return orderMapper.toResponse(find(id));
    }

    // =====================================================================
    // Edit an open order
    // =====================================================================

    @Override
    @Transactional
    public OrderResponse updateDetails(Long id, UpdateOrderRequest request) {
        Order order = findOpen(id);
        order.setCustomer(request.customerId() == null ? null : findCustomer(request.customerId()));
        switch (order.getOrderType()) {
            case DINE_IN -> {
                if (request.tableId() == null) {
                    throw BusinessValidationException.field("tableId", "Dine-in orders need a table");
                }
                if (order.getTable() == null || !order.getTable().getId().equals(request.tableId())) {
                    order.setTable(requireFreeTable(request.tableId(), order.getId()));
                }
            }
            case TAKEAWAY -> { /* customer only */ }
            case DELIVERY -> applyDelivery(order, request.deliveryAddress(),
                    request.deliveryFee() != null ? request.deliveryFee() : order.getDeliveryFee());
        }
        return recalcAndReturn(order);
    }

    @Override
    @Transactional
    public OrderResponse addItem(Long orderId, AddOrderItemRequest request) {
        Order order = findOpen(orderId);
        ItemSize size = itemSizeRepository.findById(request.itemSizeId())
                .orElseThrow(() -> new ResourceNotFoundException("Item size", request.itemSizeId()));
        if (!size.isActive() || !size.getItem().isActive() || !size.getItem().getCategory().isActive()) {
            throw new BusinessValidationException(size.getItem().getName() + " (" + size.getName() + ") is not on sale");
        }
        if (size.getRecipeLines().isEmpty()) {
            throw new BusinessValidationException(size.getItem().getName() + " (" + size.getName()
                    + ") has no recipe yet and cannot be sold");
        }
        String note = blankToNull(request.kitchenNote());
        // Merge into an identical unsent line (same size, same note, no discount).
        OrderItem existing = order.activeItems().stream()
                .filter(i -> !i.isSent() && !i.hasDiscount()
                        && i.getItemSize().getId().equals(size.getId())
                        && Objects.equals(i.getKitchenNote(), note))
                .findFirst().orElse(null);
        if (existing != null) {
            int qty = existing.getQuantity() + request.quantity();
            if (qty > 999) {
                throw BusinessValidationException.field("quantity", "Quantity must be at most 999");
            }
            existing.setQuantity(qty);
        } else {
            OrderItem line = new OrderItem();
            line.setItemSize(size);
            line.setItemNameSnapshot(size.getItem().getName());
            line.setSizeNameSnapshot(size.getName());
            line.setCategoryNameSnapshot(size.getItem().getCategory().getName());
            line.setUnitPrice(size.getSellingPrice());
            line.setQuantity(request.quantity());
            line.setKitchenNote(note);
            order.addItem(line);
        }
        return recalcAndReturn(order);
    }

    @Override
    @Transactional
    public OrderResponse updateItem(Long orderId, Long lineId, UpdateOrderItemRequest request) {
        Order order = findOpen(orderId);
        OrderItem line = findActiveLine(order, lineId);
        if (line.isSent()) {
            throw new InvalidOrderStateException("This item was already sent to the kitchen and cannot be changed");
        }
        line.setQuantity(request.quantity());
        line.setKitchenNote(blankToNull(request.kitchenNote()));
        return recalcAndReturn(order);
    }

    @Override
    @Transactional
    public OrderResponse removeItem(Long orderId, Long lineId, RemoveOrderItemRequest request) {
        Order order = findOpen(orderId);
        OrderItem line = findActiveLine(order, lineId);
        if (!line.isSent()) {
            order.getItems().remove(line); // never reached the kitchen: just delete it
            return recalcAndReturn(order);
        }
        if (request == null || request.reason() == null || request.reason().isBlank()) {
            throw BusinessValidationException.field("reason", "A reason is required to remove an item sent to the kitchen");
        }
        User approver = approvalService.requireApproval(request.approval(), "remove an item sent to the kitchen");
        User user = userService.currentUserEntity();
        Map<Long, BigDecimal> qty = RecipeCalculator.requirements(line.getItemSize(), line.getQuantity());
        String note = order.getOrderNo() + ": removed " + line.getQuantity() + " × " + line.getItemNameSnapshot()
                + " (" + line.getSizeNameSnapshot() + ") – " + request.reason().trim();
        if (request.recordAsWastage()) {
            stockService.recordPreparedWastage(qty, order.getId(), note, user);
        } else {
            stockService.returnToStock(qty, order.getId(), note, user);
        }
        line.setStatus(OrderItemStatus.REMOVED);
        line.setRemovedReason(request.reason().trim());
        line.setRemovedApprovedBy(approver);
        return recalcAndReturn(order);
    }

    // =====================================================================
    // Discounts (spec §3.7)
    // =====================================================================

    @Override
    @Transactional
    public OrderResponse setLineDiscount(Long orderId, Long lineId, DiscountRequest request) {
        Order order = findOpen(orderId);
        OrderItem line = findActiveLine(order, lineId);
        if (request.clears()) {
            line.setDiscountType(null);
            line.setDiscountValue(null);
            line.setDiscountReason(null);
            line.setDiscountNote(null);
        } else {
            validateDiscount(request, line.getLineGross());
            line.setDiscountType(request.type());
            line.setDiscountValue(MoneyUtils.scale(request.value()));
            line.setDiscountReason(request.reason());
            line.setDiscountNote(blankToNull(request.note()));
        }
        pricingService.recalculate(order);
        enforceDiscountLimit(order, request);
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse setOrderDiscount(Long orderId, DiscountRequest request) {
        Order order = findOpen(orderId);
        if (request.clears()) {
            order.setOrderDiscountType(null);
            order.setOrderDiscountValue(null);
            order.setDiscountReason(null);
            order.setDiscountNote(null);
        } else {
            pricingService.recalculate(order);
            validateDiscount(request, order.getItemsSubtotal());
            order.setOrderDiscountType(request.type());
            order.setOrderDiscountValue(MoneyUtils.scale(request.value()));
            order.setDiscountReason(request.reason());
            order.setDiscountNote(blankToNull(request.note()));
        }
        pricingService.recalculate(order);
        enforceDiscountLimit(order, request);
        return orderMapper.toResponse(order);
    }

    // =====================================================================
    // Kitchen (spec FR-6.3)
    // =====================================================================

    @Override
    @Transactional
    public KotResponse sendToKitchen(Long orderId) {
        Order order = findOpen(orderId);
        List<OrderItem> unsent = order.activeItems().stream().filter(i -> !i.isSent()).toList();
        if (unsent.isEmpty()) {
            throw new InvalidOrderStateException("There are no new items to send to the kitchen");
        }
        User user = userService.currentUserEntity();
        int batch = order.getKotBatchCount() + 1;

        Map<Long, BigDecimal> requirements = new LinkedHashMap<>();
        for (OrderItem line : unsent) {
            line.setUnitCost(RecipeCalculator.unitCost(line.getItemSize())); // cost snapshot (FR-6.9)
            RecipeCalculator.requirements(line.getItemSize(), line.getQuantity())
                    .forEach((ingredientId, qty) -> requirements.merge(ingredientId, qty, BigDecimal::add));
        }
        stockService.consume(requirements, order.getId(), order.getOrderNo() + " KOT #" + batch,
                settingsService.getSettings().allowNegativeStock(), user);

        unsent.forEach(line -> line.setKotBatchNo(batch));
        order.setKotBatchCount(batch);
        orderRepository.save(order);
        return orderMapper.toKot(order, batch, user.getFullName());
    }

    @Override
    @Transactional(readOnly = true)
    public KotResponse getKot(Long orderId, int batchNo) {
        Order order = find(orderId);
        if (batchNo < 1 || batchNo > order.getKotBatchCount()) {
            throw new ResourceNotFoundException("KOT #" + batchNo + " not found for order " + order.getOrderNo());
        }
        return orderMapper.toKot(order, batchNo, userService.currentUserEntity().getFullName());
    }

    // =====================================================================
    // Payment (spec §3.8.3)
    // =====================================================================

    @Override
    @Transactional
    public BillResponse pay(Long orderId, PaymentRequest request) {
        Order order = findOpen(orderId);
        pricingService.recalculate(order);
        if (order.activeItems().isEmpty()) {
            throw new InvalidOrderStateException("Add at least one item before taking payment");
        }
        if (order.hasUnsentItems()) {
            throw new InvalidOrderStateException("Send all items to the kitchen before taking payment");
        }
        BigDecimal due = order.getGrandTotal();
        BigDecimal received;
        if (request.method() == PaymentMethod.CASH) {
            if (request.amountReceived() == null) {
                throw BusinessValidationException.field("amountReceived", "Enter the cash amount received");
            }
            received = MoneyUtils.scale(request.amountReceived());
            if (received.compareTo(due) < 0) {
                throw BusinessValidationException.field("amountReceived",
                        "Cash received must be at least " + MoneyUtils.formatRs(due));
            }
        } else {
            received = due;
        }
        User user = userService.currentUserEntity();
        LocalDateTime now = LocalDateTime.now();

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setMethod(request.method());
        payment.setAmountDue(due);
        payment.setAmountReceived(received);
        payment.setChangeAmount(MoneyUtils.scale(received.subtract(due)));
        payment.setCardReference(request.method() == PaymentMethod.CARD ? blankToNull(request.cardReference()) : null);
        payment.setReceivedBy(user);
        payment.setPaidAt(now);
        paymentRepository.save(payment);

        order.setPayment(payment);
        order.setStatus(OrderStatus.PAID);
        order.setPaidBy(user);
        order.setPaidAt(now);
        orderRepository.save(order);
        log.info("Order {} paid {} by {} ({})", order.getOrderNo(), MoneyUtils.formatRs(due), request.method(),
                user.getUsername());
        return new BillResponse(settingsService.getSettings(), orderMapper.toResponse(order), false);
    }

    @Override
    @Transactional(readOnly = true)
    public BillResponse getBill(Long orderId) {
        Order order = find(orderId);
        if (order.getStatus() != OrderStatus.PAID && order.getStatus() != OrderStatus.VOIDED) {
            throw new InvalidOrderStateException("A bill is available only for paid orders");
        }
        return new BillResponse(settingsService.getSettings(), orderMapper.toResponse(order), true);
    }

    // =====================================================================
    // Cancel / void (spec FR-6.6, FR-6.7)
    // =====================================================================

    @Override
    @Transactional
    public OrderResponse cancel(Long orderId, CancelOrderRequest request) {
        Order order = findOpen(orderId);
        User approver = approvalService.requireApproval(request.approval(), "cancel this order");
        closeWithStock(order, request, approver, OrderStatus.CANCELLED);
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse voidOrder(Long orderId, CancelOrderRequest request) {
        Order order = find(orderId);
        if (order.getStatus() != OrderStatus.PAID) {
            throw new InvalidOrderStateException("Only paid orders can be voided");
        }
        if (!order.getPaidAt().toLocalDate().equals(LocalDate.now())) {
            throw new InvalidOrderStateException("Paid orders can be voided only on the same business day");
        }
        User approver = approvalService.requireApproval(request.approval(), "void this paid order");
        closeWithStock(order, request, approver, OrderStatus.VOIDED);
        return orderMapper.toResponse(order);
    }

    // =====================================================================
    // helpers
    // =====================================================================

    private void closeWithStock(Order order, CancelOrderRequest request, User approver, OrderStatus newStatus) {
        User user = userService.currentUserEntity();
        Map<Long, BigDecimal> quantities = new LinkedHashMap<>();
        order.activeItems().stream().filter(OrderItem::isSent).forEach(line ->
                RecipeCalculator.requirements(line.getItemSize(), line.getQuantity())
                        .forEach((id, qty) -> quantities.merge(id, qty, BigDecimal::add)));
        String note = order.getOrderNo() + " " + newStatus.name().toLowerCase() + ": " + request.reason().trim();
        if (!quantities.isEmpty()) {
            if (request.returnStock()) {
                stockService.returnToStock(quantities, order.getId(), note, user);
            } else {
                stockService.recordPreparedWastage(quantities, order.getId(), note, user);
            }
        }
        order.setStatus(newStatus);
        order.setCancelledBy(user);
        order.setCancelApprovedBy(approver);
        order.setCancelledAt(LocalDateTime.now());
        order.setCancelReason(request.reason().trim());
        orderRepository.save(order);
        log.info("Order {} {} by {} (approved by {})", order.getOrderNo(), newStatus, user.getUsername(),
                approver.getUsername());
    }

    private void validateDiscount(DiscountRequest request, BigDecimal base) {
        if (request.reason() == null) {
            throw BusinessValidationException.field("reason", "Choose a discount reason");
        }
        if (request.reason() == DiscountReason.OTHER && (request.note() == null || request.note().isBlank())) {
            throw BusinessValidationException.field("note", "Describe the reason for 'Other'");
        }
        if (request.type() == DiscountType.PERCENT && request.value().compareTo(MoneyUtils.HUNDRED) > 0) {
            throw BusinessValidationException.field("value", "Percentage must be between 0 and 100");
        }
        if (request.type() == DiscountType.AMOUNT && request.value().compareTo(base) > 0) {
            throw BusinessValidationException.field("value",
                    "Discount cannot exceed " + MoneyUtils.formatRs(base));
        }
    }

    /** Cashiers need admin approval when total discounts exceed the limit % of the gross (FR-7.4). */
    private void enforceDiscountLimit(Order order, DiscountRequest request) {
        BigDecimal gross = order.activeItems().stream().map(OrderItem::getLineGross)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDiscount = order.activeItems().stream().map(OrderItem::getDiscountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add).add(order.getOrderDiscountAmount());
        if (gross.signum() == 0 || totalDiscount.signum() == 0) {
            return;
        }
        BigDecimal limit = settingsService.getSettings().cashierMaxDiscountPercent();
        BigDecimal maxAllowed = MoneyUtils.percentOf(gross, limit);
        if (totalDiscount.compareTo(maxAllowed) > 0) {
            String action = "give a discount above " + limit.stripTrailingZeros().toPlainString() + "% ("
                    + MoneyUtils.formatRs(maxAllowed) + ")";
            order.setDiscountApprovedBy(approvalService.requireApproval(request.approval(), action));
        }
    }

    private void applyDelivery(Order order, String address, BigDecimal fee) {
        if (order.getCustomer() == null) {
            throw BusinessValidationException.field("customerId", "Delivery orders need a customer");
        }
        String addr = blankToNull(address);
        if (addr == null) {
            addr = blankToNull(order.getCustomer().getAddress());
        }
        if (addr == null) {
            throw BusinessValidationException.field("deliveryAddress", "Enter a delivery address");
        }
        order.setDeliveryAddress(addr);
        order.setDeliveryFee(MoneyUtils.scale(fee));
    }

    private RestaurantTable requireFreeTable(Long tableId, Long currentOrderId) {
        if (tableId == null) {
            throw BusinessValidationException.field("tableId", "Dine-in orders need a table");
        }
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table", tableId));
        if (!table.isActive()) {
            throw BusinessValidationException.field("tableId", "Table " + table.getTableNo() + " is not in use");
        }
        boolean occupied = currentOrderId == null
                ? orderRepository.existsByTableIdAndStatus(tableId, OrderStatus.OPEN)
                : orderRepository.existsByTableIdAndStatusAndIdNot(tableId, OrderStatus.OPEN, currentOrderId);
        if (occupied) {
            throw BusinessValidationException.field("tableId", "Table " + table.getTableNo() + " already has an open order");
        }
        return table;
    }

    private OrderResponse recalcAndReturn(Order order) {
        pricingService.recalculate(order);
        orderRepository.save(order);
        return orderMapper.toResponse(order);
    }

    private Order find(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }

    private Order findOpen(Long id) {
        Order order = find(id);
        if (order.getStatus() != OrderStatus.OPEN) {
            throw new InvalidOrderStateException("Order " + order.getOrderNo() + " is "
                    + order.getStatus().name().toLowerCase() + " and can no longer be changed");
        }
        return order;
    }

    private OrderItem findActiveLine(Order order, Long lineId) {
        return order.activeItems().stream().filter(i -> i.getId().equals(lineId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Order line", lineId));
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
