package lk.acpt.sukiri_pos.service;

import java.util.List;

import lk.acpt.sukiri_pos.dto.request.IngredientRequest;
import lk.acpt.sukiri_pos.dto.response.IngredientResponse;
import lk.acpt.sukiri_pos.entity.enums.StockStatus;

public interface IngredientService {

    List<IngredientResponse> search(String search, StockStatus status, boolean activeOnly);

    IngredientResponse getById(Long id);

    IngredientResponse create(IngredientRequest request);

    IngredientResponse update(Long id, IngredientRequest request);
}
