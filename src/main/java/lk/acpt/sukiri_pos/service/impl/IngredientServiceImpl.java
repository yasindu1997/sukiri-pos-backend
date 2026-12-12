package lk.acpt.sukiri_pos.service.impl;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.request.IngredientRequest;
import lk.acpt.sukiri_pos.dto.response.IngredientResponse;
import lk.acpt.sukiri_pos.entity.Ingredient;
import lk.acpt.sukiri_pos.entity.enums.StockStatus;
import lk.acpt.sukiri_pos.exception.BusinessValidationException;
import lk.acpt.sukiri_pos.exception.DuplicateResourceException;
import lk.acpt.sukiri_pos.exception.ResourceNotFoundException;
import lk.acpt.sukiri_pos.mapper.IngredientMapper;
import lk.acpt.sukiri_pos.repository.IngredientRepository;
import lk.acpt.sukiri_pos.security.SecurityUtils;
import lk.acpt.sukiri_pos.service.IngredientService;
import lk.acpt.sukiri_pos.util.MoneyUtils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IngredientServiceImpl implements IngredientService {

    private final IngredientRepository ingredientRepository;
    private final IngredientMapper ingredientMapper;

    @Override
    @Transactional(readOnly = true)
    public List<IngredientResponse> search(String search, StockStatus status, boolean activeOnly) {
        String q = search == null ? null : search.trim().toLowerCase(Locale.ROOT);
        boolean admin = SecurityUtils.isAdmin();
        return ingredientRepository.findAllByOrderByNameAsc().stream()
                .filter(i -> !activeOnly || i.isActive())
                .filter(i -> q == null || q.isEmpty() || i.getName().toLowerCase(Locale.ROOT).contains(q))
                .filter(i -> status == null || i.getStatus() == status)
                .map(i -> ingredientMapper.toResponse(i, admin))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public IngredientResponse getById(Long id) {
        return ingredientMapper.toResponse(find(id), SecurityUtils.isAdmin());
    }

    @Override
    @Transactional
    public IngredientResponse create(IngredientRequest request) {
        String name = request.name().trim();
        if (ingredientRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("An ingredient named '" + name + "' already exists");
        }
        Ingredient ingredient = new Ingredient();
        ingredient.setName(name);
        ingredient.setUnit(request.unit());
        ingredient.setReorderLevel(MoneyUtils.scaleQty(request.reorderLevel()));
        ingredient.setActive(request.active());
        return ingredientMapper.toResponse(ingredientRepository.save(ingredient), true);
    }

    @Override
    @Transactional
    public IngredientResponse update(Long id, IngredientRequest request) {
        Ingredient ingredient = find(id);
        String name = request.name().trim();
        if (ingredientRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("An ingredient named '" + name + "' already exists");
        }
        if (ingredient.getUnit() != request.unit() && ingredient.getStockQty().signum() != 0) {
            throw BusinessValidationException.field("unit", "The unit can only be changed while stock is zero");
        }
        ingredient.setName(name);
        ingredient.setUnit(request.unit());
        ingredient.setReorderLevel(MoneyUtils.scaleQty(request.reorderLevel()));
        ingredient.setActive(request.active());
        return ingredientMapper.toResponse(ingredient, true);
    }

    private Ingredient find(Long id) {
        return ingredientRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ingredient", id));
    }
}
