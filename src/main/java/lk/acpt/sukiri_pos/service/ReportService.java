package lk.acpt.sukiri_pos.service;

import java.time.LocalDate;

import lk.acpt.sukiri_pos.dto.response.LowStockReportResponse;
import lk.acpt.sukiri_pos.dto.response.PurchaseReportResponse;
import lk.acpt.sukiri_pos.dto.response.SalesReportResponse;
import lk.acpt.sukiri_pos.dto.response.StockValuationResponse;
import lk.acpt.sukiri_pos.dto.response.WastageReportResponse;
import lk.acpt.sukiri_pos.util.DateRangeUtils.Period;

public interface ReportService {

    SalesReportResponse salesReport(Period period, LocalDate date);

    /** The same report as CSV (amount columns are in Rs.). */
    String salesReportCsv(Period period, LocalDate date);

    LowStockReportResponse lowStock();

    StockValuationResponse stockValuation();

    WastageReportResponse wastage(LocalDate from, LocalDate to);

    PurchaseReportResponse purchases(LocalDate from, LocalDate to);
}
