package lk.acpt.sukiri_pos.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.common.PageResponse;
import lk.acpt.sukiri_pos.dto.request.PurchaseRequest;
import lk.acpt.sukiri_pos.dto.response.PurchaseResponse;
import lk.acpt.sukiri_pos.entity.Ingredient;
import lk.acpt.sukiri_pos.entity.Purchase;
import lk.acpt.sukiri_pos.entity.PurchaseLine;
import lk.acpt.sukiri_pos.entity.Supplier;
import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.exception.BusinessValidationException;
import lk.acpt.sukiri_pos.exception.ResourceNotFoundException;
import lk.acpt.sukiri_pos.mapper.PurchaseMapper;
import lk.acpt.sukiri_pos.repository.IngredientRepository;
import lk.acpt.sukiri_pos.repository.PurchaseRepository;
import lk.acpt.sukiri_pos.repository.SupplierRepository;
import lk.acpt.sukiri_pos.service.PurchaseService;
import lk.acpt.sukiri_pos.service.StockService;
import lk.acpt.sukiri_pos.service.UserService;
import lk.acpt.sukiri_pos.util.MoneyUtils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final IngredientRepository ingredientRepository;
    private final StockService stockService;
    private final UserService userService;
    private final PurchaseMapper purchaseMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PurchaseResponse> search(LocalDate from, LocalDate to, Long supplierId, Pageable pageable) {
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(30) : from;
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "purchaseDate", "id"));
        return PageResponse.of(purchaseRepository.search(start, end, supplierId, sorted), purchaseMapper::toSummary);
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseResponse getById(Long id) {
        return purchaseMapper.toResponse(purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase", id)));
    }

    @Override
    @Transactional
    public PurchaseResponse create(PurchaseRequest request) {
        Supplier supplier = supplierRepository.findById(request.supplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", request.supplierId()));
        if (!supplier.isActive()) {
            throw BusinessValidationException.field("supplierId", "Supplier is inactive");
        }
        Set<Long> seen = new HashSet<>();
        for (PurchaseRequest.Line line : request.lines()) {
            if (!seen.add(line.ingredientId())) {
                throw new BusinessValidationException("Each ingredient can appear only once per purchase");
            }
        }
        User user = userService.currentUserEntity();

        Purchase purchase = new Purchase();
        purchase.setSupplier(supplier);
        purchase.setPurchaseDate(request.purchaseDate());
        purchase.setInvoiceNo(request.invoiceNo() == null ? null : request.invoiceNo().trim());
        purchase.setCreatedBy(user);

        BigDecimal total = BigDecimal.ZERO;
        for (PurchaseRequest.Line req : request.lines()) {
            Ingredient ingredient = ingredientRepository.findById(req.ingredientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ingredient", req.ingredientId()));
            BigDecimal qty = MoneyUtils.scaleQty(req.quantity());
            BigDecimal lineTotal = MoneyUtils.scale(req.lineTotal());
            PurchaseLine line = new PurchaseLine();
            line.setIngredient(ingredient);
            line.setQuantity(qty);
            line.setLineTotal(lineTotal);
            line.setUnitPrice(lineTotal.divide(qty, 4, RoundingMode.HALF_UP));
            purchase.addLine(line);
            total = total.add(lineTotal);
        }
        purchase.setTotalAmount(MoneyUtils.scale(total));
        purchaseRepository.save(purchase);

        String note = "Purchase #" + purchase.getId() + " from " + supplier.getName()
                + (purchase.getInvoiceNo() == null || purchase.getInvoiceNo().isEmpty()
                        ? "" : " (invoice " + purchase.getInvoiceNo() + ")");
        for (PurchaseLine line : purchase.getLines()) {
            stockService.receive(line.getIngredient().getId(), line.getQuantity(), line.getUnitPrice(),
                    purchase.getId(), note, user);
        }
        return purchaseMapper.toResponse(purchase);
    }
}
