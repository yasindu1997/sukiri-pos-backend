package lk.acpt.sukiri_pos.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import lk.acpt.sukiri_pos.entity.Ingredient;
import lk.acpt.sukiri_pos.entity.StockMovement;
import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.entity.enums.Unit;
import lk.acpt.sukiri_pos.exception.InsufficientStockException;
import lk.acpt.sukiri_pos.mapper.StockMapper;
import lk.acpt.sukiri_pos.repository.IngredientRepository;
import lk.acpt.sukiri_pos.repository.StockMovementRepository;
import lk.acpt.sukiri_pos.repository.WastageRecordRepository;
import lk.acpt.sukiri_pos.service.UserService;

@ExtendWith(MockitoExtension.class)
class StockServiceImplTest {

    @Mock IngredientRepository ingredientRepository;
    @Mock StockMovementRepository movementRepository;
    @Mock WastageRecordRepository wastageRepository;
    @Mock UserService userService;
    @Mock StockMapper stockMapper;

    @InjectMocks StockServiceImpl stockService;

    private final User user = new User();
    private Ingredient chicken;

    @BeforeEach
    void setUp() {
        chicken = new Ingredient();
        chicken.setId(1L);
        chicken.setName("Chicken");
        chicken.setUnit(Unit.G);
    }

    @Test
    void receiveUsesWeightedAverageCost() {
        chicken.setStockQty(new BigDecimal("1000.000"));
        chicken.setAvgCost(new BigDecimal("1.0000"));
        when(ingredientRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(chicken));
        when(movementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));

        // 1000 g @ Rs. 1.00 + 3000 g @ Rs. 2.00 → (1000 + 6000) / 4000 = Rs. 1.75 per g
        stockService.receive(1L, new BigDecimal("3000"), new BigDecimal("2.0000"), 10L, "test", user);

        assertThat(chicken.getStockQty()).isEqualByComparingTo("4000");
        assertThat(chicken.getAvgCost()).isEqualByComparingTo("1.7500");
    }

    @Test
    void receiveWithNoStockTakesPurchasePrice() {
        chicken.setStockQty(new BigDecimal("-50.000")); // negative stock is allowed by setting
        chicken.setAvgCost(new BigDecimal("1.2000"));
        when(ingredientRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(chicken));
        when(movementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));

        stockService.receive(1L, new BigDecimal("500"), new BigDecimal("1.4500"), 11L, "test", user);

        assertThat(chicken.getAvgCost()).isEqualByComparingTo("1.4500");
        assertThat(chicken.getStockQty()).isEqualByComparingTo("450");
    }

    @Test
    void consumeRejectsInsufficientStockAndNamesIngredient() {
        chicken.setStockQty(new BigDecimal("100.000"));
        when(ingredientRepository.findAllByIdForUpdate(anyCollection())).thenReturn(List.of(chicken));

        assertThatThrownBy(() -> stockService.consume(Map.of(1L, new BigDecimal("120.000")), 5L, "KOT", false, user))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Chicken");
        assertThat(chicken.getStockQty()).isEqualByComparingTo("100");
        verify(movementRepository, never()).save(any());
    }

    @Test
    void consumeAllowsNegativeWhenEnabled() {
        chicken.setStockQty(new BigDecimal("100.000"));
        when(ingredientRepository.findAllByIdForUpdate(anyCollection())).thenReturn(List.of(chicken));
        when(movementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));

        stockService.consume(Map.of(1L, new BigDecimal("120.000")), 5L, "KOT", true, user);

        assertThat(chicken.getStockQty()).isEqualByComparingTo("-20");
    }
}
