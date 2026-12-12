package lk.acpt.sukiri_pos.service;

import lk.acpt.sukiri_pos.dto.response.DashboardResponse;

public interface DashboardService {

    /** Admin or cashier dashboard, depending on the logged-in user (spec §3.11). */
    DashboardResponse dashboard();
}
