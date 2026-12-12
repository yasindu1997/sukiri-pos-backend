package lk.acpt.sukiri_pos.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lk.acpt.sukiri_pos.dto.request.StockAdjustmentRequest;
import lk.acpt.sukiri_pos.dto.request.WastageRequest;
import lk.acpt.sukiri_pos.dto.response.StockMovementResponse;
import lk.acpt.sukiri_pos.dto.response.WastageResponse;
import lk.acpt.sukiri_pos.service.StockService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/stock")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @PostMapping("/wastage")
    @ResponseStatus(HttpStatus.CREATED)
    public WastageResponse recordWastage(@Valid @RequestBody WastageRequest request) {
        return stockService.recordWastage(request);
    }

    @PostMapping("/adjustments")
    @ResponseStatus(HttpStatus.CREATED)
    public StockMovementResponse adjust(@Valid @RequestBody StockAdjustmentRequest request) {
        return stockService.adjust(request);
    }
}
