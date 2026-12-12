package lk.acpt.sukiri_pos.service;

import java.util.List;

import lk.acpt.sukiri_pos.dto.request.ItemRequest;
import lk.acpt.sukiri_pos.dto.request.RecipeLineRequest;
import lk.acpt.sukiri_pos.dto.response.ItemResponse;
import lk.acpt.sukiri_pos.dto.response.PosMenuResponse;

public interface ItemService {

    List<ItemResponse> search(Long categoryId, String search, boolean activeOnly);

    ItemResponse getById(Long id);

    ItemResponse create(ItemRequest request);

    ItemResponse update(Long id, ItemRequest request);

    /** Replaces the recipe of one size and returns the updated item. */
    ItemResponse replaceRecipe(Long sizeId, List<RecipeLineRequest> lines);

    PosMenuResponse posMenu();
}
