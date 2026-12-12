package lk.acpt.sukiri_pos.controller;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lk.acpt.sukiri_pos.dto.response.LowStockReportResponse;
import lk.acpt.sukiri_pos.dto.response.PurchaseReportResponse;
import lk.acpt.sukiri_pos.dto.response.SalesReportResponse;
import lk.acpt.sukiri_pos.dto.response.StockValuationResponse;
import lk.acpt.sukiri_pos.dto.response.WastageReportResponse;
import lk.acpt.sukiri_pos.service.ReportService;
import lk.acpt.sukiri_pos.util.DateRangeUtils.Period;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/sales")
    @PreAuthorize("hasRole('ADMIN')")
    public SalesReportResponse sales(@RequestParam(defaultValue = "DAILY") Period period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reportService.salesReport(period, date == null ? LocalDate.now() : date);
    }

    @GetMapping("/sales/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> salesCsv(@RequestParam(defaultValue = "DAILY") Period period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate day = date == null ? LocalDate.now() : date;
        // UTF-8 BOM so Excel shows the en dash and other characters correctly
        byte[] body = ("﻿" + reportService.salesReportCsv(period, day)).getBytes(StandardCharsets.UTF_8);
        String filename = "sukiri-sales-" + period.name().toLowerCase() + "-" + day + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(body);
    }

    /** Cashiers can view it too; cost columns are hidden for them (spec FR-10.13). */
    @GetMapping("/low-stock")
    public LowStockReportResponse lowStock() {
        return reportService.lowStock();
    }

    @GetMapping("/stock-valuation")
    @PreAuthorize("hasRole('ADMIN')")
    public StockValuationResponse stockValuation() {
        return reportService.stockValuation();
    }

    @GetMapping("/wastage")
    @PreAuthorize("hasRole('ADMIN')")
    public WastageReportResponse wastage(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.wastage(from, to);
    }

    @GetMapping("/purchases")
    @PreAuthorize("hasRole('ADMIN')")
    public PurchaseReportResponse purchases(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.purchases(from, to);
    }
}
