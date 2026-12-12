package lk.acpt.sukiri_pos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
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
import lk.acpt.sukiri_pos.dto.request.ItemRequest;
import lk.acpt.sukiri_pos.dto.request.RecipeLineRequest;
import lk.acpt.sukiri_pos.dto.response.ItemResponse;
import lk.acpt.sukiri_pos.dto.response.PosMenuResponse;
import lk.acpt.sukiri_pos.service.ItemService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@Validated
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @GetMapping("/items")
    public List<ItemResponse> search(@RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return itemService.search(categoryId, search, activeOnly);
    }

    @GetMapping("/items/{id}")
    public ItemResponse getById(@PathVariable Long id) {
        return itemService.getById(id);
    }

    @PostMapping("/items")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse create(@Valid @RequestBody ItemRequest request) {
        return itemService.create(request);
    }

    @PutMapping("/items/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ItemResponse update(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return itemService.update(id, request);
    }

    @PutMapping("/item-sizes/{sizeId}/recipe")
    @PreAuthorize("hasRole('ADMIN')")
    public ItemResponse replaceRecipe(@PathVariable Long sizeId,
            @RequestBody List<@Valid RecipeLineRequest> lines) {
        return itemService.replaceRecipe(sizeId, lines);
    }

    @GetMapping("/menu/pos")
    public PosMenuResponse posMenu() {
        return itemService.posMenu();
    }
}
