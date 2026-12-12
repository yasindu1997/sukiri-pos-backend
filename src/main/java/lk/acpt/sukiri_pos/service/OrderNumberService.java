package lk.acpt.sukiri_pos.service;

/** Generates ORD-YYYYMMDD-NNNN; the counter restarts each day (spec FR-6.1). */
public interface OrderNumberService {

    String nextOrderNumber();
}
