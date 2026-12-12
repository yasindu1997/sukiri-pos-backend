package lk.acpt.sukiri_pos.service.impl;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.request.ItemRequest;
import lk.acpt.sukiri_pos.dto.request.RecipeLineRequest;
import lk.acpt.sukiri_pos.dto.response.ItemResponse;
import lk.acpt.sukiri_pos.dto.response.PosMenuResponse;
import lk.acpt.sukiri_pos.entity.Category;
import lk.acpt.sukiri_pos.entity.Ingredient;
import lk.acpt.sukiri_pos.entity.Item;
import lk.acpt.sukiri_pos.entity.ItemSize;
import lk.acpt.sukiri_pos.entity.RecipeLine;
import lk.acpt.sukiri_pos.exception.BusinessValidationException;
import lk.acpt.sukiri_pos.exception.DuplicateResourceException;
import lk.acpt.sukiri_pos.exception.ResourceNotFoundException;
import lk.acpt.sukiri_pos.mapper.ItemMapper;
import lk.acpt.sukiri_pos.repository.CategoryRepository;
import lk.acpt.sukiri_pos.repository.IngredientRepository;
import lk.acpt.sukiri_pos.repository.ItemRepository;
import lk.acpt.sukiri_pos.repository.ItemSizeRepository;
import lk.acpt.sukiri_pos.security.SecurityUtils;
import lk.acpt.sukiri_pos.service.ItemService;
import lk.acpt.sukiri_pos.util.MoneyUtils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemSizeRepository itemSizeRepository;
    private final CategoryRepository categoryRepository;
    private final IngredientRepository ingredientRepository;
    private final ItemMapper itemMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ItemResponse> search(Long categoryId, String search, boolean activeOnly) {
        String q = search == null || search.isBlank() ? null : search.trim();
        boolean admin = SecurityUtils.isAdmin();
        return itemRepository.search(categoryId, q, activeOnly).stream()
                .map(i -> itemMapper.toResponse(i, admin))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ItemResponse getById(Long id) {
        return itemMapper.toResponse(find(id), SecurityUtils.isAdmin());
    }

    @Override
    @Transactional
    public ItemResponse create(ItemRequest request) {
        Category category = findCategory(request.categoryId());
        String name = request.name().trim();
        if (itemRepository.existsByCategoryIdAndNameIgnoreCase(category.getId(), name)) {
            throw new DuplicateResourceException("'" + name + "' already exists in " + category.getName());
        }
        validateSizeNames(request.sizes());
        Item item = new Item();
        applyFields(item, request, category, name);
        for (ItemRequest.SizeRequest sr : request.sizes()) {
            if (sr.id() != null) {
                throw BusinessValidationException.field("sizes", "New items cannot reference existing sizes");
            }
            item.addSize(newSize(sr));
        }
        return itemMapper.toResponse(itemRepository.save(item), true);
    }

    @Override
    @Transactional
    public ItemResponse update(Long id, ItemRequest request) {
        Item item = find(id);
        Category category = findCategory(request.categoryId());
        String name = request.name().trim();
        if (itemRepository.existsByCategoryIdAndNameIgnoreCaseAndIdNot(category.getId(), name, id)) {
            throw new DuplicateResourceException("'" + name + "' already exists in " + category.getName());
        }
        validateSizeNames(request.sizes());
        applyFields(item, request, category, name);

        Map<Long, ItemSize> existing = new HashMap<>();
        item.getSizes().forEach(s -> existing.put(s.getId(), s));
        Set<Long> kept = new HashSet<>();
        for (ItemRequest.SizeRequest sr : request.sizes()) {
            if (sr.id() == null) {
                item.addSize(newSize(sr));
            } else {
                ItemSize size = existing.get(sr.id());
                if (size == null) {
                    throw BusinessValidationException.field("sizes", "Size " + sr.id() + " does not belong to this item");
                }
                size.setName(sr.name().trim());
                size.setSellingPrice(MoneyUtils.scale(sr.sellingPrice())); // affects new orders only (FR-2.7)
                size.setActive(sr.active());
                kept.add(sr.id());
            }
        }
        // Sizes left out are deactivated, never deleted: past orders reference them.
        existing.values().stream().filter(s -> !kept.contains(s.getId())).forEach(s -> s.setActive(false));
        if (item.getSizes().stream().noneMatch(ItemSize::isActive) && item.isActive()) {
            throw BusinessValidationException.field("sizes", "An active item needs at least one active size");
        }
        itemRepository.save(item);
        return itemMapper.toResponse(item, true);
    }

    @Override
    @Transactional
    public ItemResponse replaceRecipe(Long sizeId, List<RecipeLineRequest> lines) {
        ItemSize size = itemSizeRepository.findById(sizeId)
                .orElseThrow(() -> new ResourceNotFoundException("Item size", sizeId));
        Set<Long> seen = new HashSet<>();
        for (RecipeLineRequest l : lines) {
            if (!seen.add(l.ingredientId())) {
                throw new BusinessValidationException("Each ingredient can appear only once in a recipe");
            }
        }
        size.getRecipeLines().clear();
        itemSizeRepository.flush(); // delete old lines before inserting (unique size+ingredient)
        for (RecipeLineRequest l : lines) {
            Ingredient ingredient = ingredientRepository.findById(l.ingredientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ingredient", l.ingredientId()));
            RecipeLine line = new RecipeLine();
            line.setIngredient(ingredient);
            line.setQuantity(MoneyUtils.scaleQty(l.quantity()));
            size.addRecipeLine(line);
        }
        itemSizeRepository.save(size);
        return itemMapper.toResponse(size.getItem(), true);
    }

    @Override
    @Transactional(readOnly = true)
    public PosMenuResponse posMenu() {
        Map<Long, PosMenuResponse.Category> byCategory = new java.util.LinkedHashMap<>();
        List<Item> items = itemRepository.search(null, null, true);
        for (Item item : items) {
            if (!item.getCategory().isActive()) {
                continue;
            }
            List<PosMenuResponse.Size> sizes = item.getSizes().stream()
                    .filter(ItemSize::isActive)
                    .map(s -> itemMapper.toPosSize(item, s))
                    .toList();
            if (sizes.isEmpty()) {
                continue;
            }
            byCategory.computeIfAbsent(item.getCategory().getId(),
                    k -> new PosMenuResponse.Category(item.getCategory().getId(), item.getCategory().getName(),
                            new java.util.ArrayList<>()))
                    .items().add(new PosMenuResponse.Item(item.getId(), item.getName(), item.getDescription(),
                            item.getImageUrl(), sizes));
        }
        return new PosMenuResponse(List.copyOf(byCategory.values()));
    }

    // ---------- helpers ----------

    private void applyFields(Item item, ItemRequest request, Category category, String name) {
        item.setCategory(category);
        item.setName(name);
        item.setDescription(blankToNull(request.description()));
        item.setImageUrl(blankToNull(request.imageUrl()));
        item.setActive(request.active());
    }

    private ItemSize newSize(ItemRequest.SizeRequest sr) {
        ItemSize size = new ItemSize();
        size.setName(sr.name().trim());
        size.setSellingPrice(MoneyUtils.scale(sr.sellingPrice()));
        size.setActive(sr.active());
        return size;
    }

    private void validateSizeNames(List<ItemRequest.SizeRequest> sizes) {
        Set<String> names = new HashSet<>();
        for (ItemRequest.SizeRequest s : sizes) {
            if (!names.add(s.name().trim().toLowerCase(Locale.ROOT))) {
                throw BusinessValidationException.field("sizes", "Size names must be unique: '" + s.name() + "'");
            }
        }
    }

    private Item find(Long id) {
        return itemRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Item", id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
