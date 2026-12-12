package lk.acpt.sukiri_pos.service.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.request.TableRequest;
import lk.acpt.sukiri_pos.dto.response.TableResponse;
import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.RestaurantTable;
import lk.acpt.sukiri_pos.entity.enums.OrderStatus;
import lk.acpt.sukiri_pos.exception.BusinessValidationException;
import lk.acpt.sukiri_pos.exception.DuplicateResourceException;
import lk.acpt.sukiri_pos.exception.ResourceNotFoundException;
import lk.acpt.sukiri_pos.repository.OrderRepository;
import lk.acpt.sukiri_pos.repository.RestaurantTableRepository;
import lk.acpt.sukiri_pos.service.TableService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TableServiceImpl implements TableService {

    private final RestaurantTableRepository tableRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TableResponse> findAll(boolean activeOnly) {
        Map<Long, Order> openByTable = orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.OPEN).stream()
                .filter(o -> o.getTable() != null)
                .collect(Collectors.toMap(o -> o.getTable().getId(), Function.identity(), (a, b) -> a));
        return tableRepository.findAllByOrderByTableNoAsc().stream()
                .filter(t -> !activeOnly || t.isActive())
                .sorted(Comparator.comparing(RestaurantTable::getTableNo, TableServiceImpl::naturalCompare))
                .map(t -> toResponse(t, openByTable.get(t.getId())))
                .toList();
    }

    @Override
    @Transactional
    public TableResponse create(TableRequest request) {
        String no = request.tableNo().trim();
        if (tableRepository.existsByTableNoIgnoreCase(no)) {
            throw new DuplicateResourceException("Table " + no + " already exists");
        }
        RestaurantTable table = new RestaurantTable();
        table.setTableNo(no);
        table.setSeats(request.seats());
        table.setActive(request.active());
        return toResponse(tableRepository.save(table), null);
    }

    @Override
    @Transactional
    public TableResponse update(Long id, TableRequest request) {
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));
        String no = request.tableNo().trim();
        if (tableRepository.existsByTableNoIgnoreCaseAndIdNot(no, id)) {
            throw new DuplicateResourceException("Table " + no + " already exists");
        }
        if (!request.active() && orderRepository.existsByTableIdAndStatus(id, OrderStatus.OPEN)) {
            throw new BusinessValidationException("This table has an open order. Close it before deactivating.");
        }
        table.setTableNo(no);
        table.setSeats(request.seats());
        table.setActive(request.active());
        return toResponse(table, null);
    }

    private TableResponse toResponse(RestaurantTable t, Order open) {
        return new TableResponse(t.getId(), t.getTableNo(), t.getSeats(), t.isActive(),
                open == null ? "FREE" : "OCCUPIED",
                open == null ? null : open.getId(),
                open == null ? null : open.getOrderNo(),
                open == null ? null : open.getCreatedAt(),
                open == null ? null : open.getGrandTotal());
    }

    /** "T2" before "T10". */
    private static int naturalCompare(String a, String b) {
        String pa = a.replaceAll("\\d+$", "");
        String pb = b.replaceAll("\\d+$", "");
        int c = pa.compareToIgnoreCase(pb);
        if (c != 0) {
            return c;
        }
        String na = a.substring(pa.length());
        String nb = b.substring(pb.length());
        if (!na.isEmpty() && !nb.isEmpty()) {
            return Long.compare(Long.parseLong(na), Long.parseLong(nb));
        }
        return a.compareToIgnoreCase(b);
    }
}
