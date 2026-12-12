package lk.acpt.sukiri_pos.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
import lk.acpt.sukiri_pos.dto.request.IngredientRequest;
import lk.acpt.sukiri_pos.dto.response.IngredientResponse;
import lk.acpt.sukiri_pos.dto.response.StockMovementResponse;
import lk.acpt.sukiri_pos.entity.enums.StockStatus;
import lk.acpt.sukiri_pos.service.IngredientService;
import lk.acpt.sukiri_pos.service.StockService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;
    private final StockService stockService;

    /** Cashiers may view (cost fields hidden) for the low-stock list. */
    @GetMapping
    public List<IngredientResponse> search(@RequestParam(required = false) String search,
            @RequestParam(required = false) StockStatus status,
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return ingredientService.search(search, status, activeOnly);
    }

    @GetMapping("/{id}")
    public IngredientResponse getById(@PathVariable Long id) {
        return ingredientService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public IngredientResponse create(@Valid @RequestBody IngredientRequest request) {
        return ingredientService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public IngredientResponse update(@PathVariable Long id, @Valid @RequestBody IngredientRequest request) {
        return ingredientService.update(id, request);
    }

    @GetMapping("/{id}/movements")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<StockMovementResponse> movements(@PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 20) Pageable pageable) {
        return stockService.movements(id, from, to, pageable);
    }
}
