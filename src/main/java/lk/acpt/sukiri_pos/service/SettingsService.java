package lk.acpt.sukiri_pos.service;

import lk.acpt.sukiri_pos.dto.request.SettingsRequest;
import lk.acpt.sukiri_pos.dto.response.SettingsResponse;

public interface SettingsService {

    SettingsResponse getSettings();

    SettingsResponse update(SettingsRequest request);

    /** Inserts any missing setting with its default value (called at startup). */
    void ensureDefaults();
}
