package lk.acpt.sukiri_pos.seed;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.entity.Category;
import lk.acpt.sukiri_pos.entity.Customer;
import lk.acpt.sukiri_pos.entity.Ingredient;
import lk.acpt.sukiri_pos.entity.Item;
import lk.acpt.sukiri_pos.entity.ItemSize;
import lk.acpt.sukiri_pos.entity.Purchase;
import lk.acpt.sukiri_pos.entity.PurchaseLine;
import lk.acpt.sukiri_pos.entity.RecipeLine;
import lk.acpt.sukiri_pos.entity.RestaurantTable;
import lk.acpt.sukiri_pos.entity.Supplier;
import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.entity.enums.Role;
import lk.acpt.sukiri_pos.entity.enums.Unit;
import lk.acpt.sukiri_pos.repository.CategoryRepository;
import lk.acpt.sukiri_pos.repository.CustomerRepository;
import lk.acpt.sukiri_pos.repository.IngredientRepository;
import lk.acpt.sukiri_pos.repository.ItemRepository;
import lk.acpt.sukiri_pos.repository.PurchaseRepository;
import lk.acpt.sukiri_pos.repository.RestaurantTableRepository;
import lk.acpt.sukiri_pos.repository.SupplierRepository;
import lk.acpt.sukiri_pos.repository.UserRepository;
import lk.acpt.sukiri_pos.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Development sample data (spec §9), only with the {@code dev} profile and only into an empty menu.
 * Prices are examples. Sprite and Watalappan start LOW to demonstrate the low-stock report.
 */
@Slf4j
@Component
@Profile("dev")
@Order(2)
@RequiredArgsConstructor
public class DevDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final IngredientRepository ingredientRepository;
    private final SupplierRepository supplierRepository;
    private final PurchaseRepository purchaseRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final StockService stockService;
    private final PasswordEncoder passwordEncoder;

    private final Map<String, Ingredient> ing = new HashMap<>();

    @Override
    @Transactional
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }
        User admin = userRepository.findByUsername("admin").orElseThrow();
        seedCashier();
        Supplier foods = supplier("Lanka Fresh Foods", "0112345678", "45 Main St, Pettah");
        Supplier drinks = supplier("Colombo Beverages", "0117654321", "8 Baseline Rd, Colombo 9");

        // name, unit, reorder level, purchased qty, purchase total (Rs.)
        ingredient("Godamba roti", Unit.G, 3000, 15000, 6750, foods);
        ingredient("Basmati rice", Unit.G, 5000, 25000, 17500, foods);
        ingredient("Chicken", Unit.G, 3000, 15000, 21750, foods);
        ingredient("Eggs", Unit.PCS, 30, 150, 7500, foods);
        ingredient("Cheese", Unit.G, 500, 2000, 7000, foods);
        ingredient("Mixed vegetables", Unit.G, 2000, 10000, 4000, foods);
        ingredient("Cooking oil", Unit.ML, 2000, 10000, 6500, foods);
        ingredient("Prawns", Unit.G, 1000, 4000, 12000, foods);
        ingredient("Egg noodles", Unit.G, 2000, 8000, 4800, foods);
        ingredient("Spices and sauces", Unit.G, 500, 3000, 3000, foods);
        ingredient("Watalappan portion", Unit.PCS, 10, 8, 1600, foods);
        ingredient("Coca-Cola 400ml bottle", Unit.PCS, 24, 96, 14400, drinks);
        ingredient("Sprite 400ml bottle", Unit.PCS, 24, 20, 3000, drinks);
        ingredient("Water bottle 500ml", Unit.PCS, 24, 72, 5040, drinks);
        receiveAll(admin, foods, drinks);

        Category kottu = category("Kottu", 1);
        Category friedRice = category("Fried Rice", 2);
        Category riceCurry = category("Rice & Curry", 3);
        Category noodles = category("Noodles", 4);
        Category beverages = category("Beverages", 5);
        Category desserts = category("Desserts", 6);

        // Full / Half recipes: {ingredient, full qty, half qty}
        fullHalf(kottu, "Chicken Kottu", 1200, 800, new Object[][] {
                { "Godamba roti", 250, 150 }, { "Chicken", 120, 70 }, { "Eggs", 1, 1 },
                { "Mixed vegetables", 50, 30 }, { "Cooking oil", 20, 12 }, { "Spices and sauces", 15, 10 } });
        fullHalf(kottu, "Egg Kottu", 950, 650, new Object[][] {
                { "Godamba roti", 250, 150 }, { "Eggs", 2, 1 }, { "Mixed vegetables", 50, 30 },
                { "Cooking oil", 20, 12 }, { "Spices and sauces", 15, 10 } });
        fullHalf(kottu, "Cheese Kottu", 1450, 950, new Object[][] {
                { "Godamba roti", 250, 150 }, { "Chicken", 100, 60 }, { "Cheese", 60, 35 }, { "Eggs", 1, 1 },
                { "Mixed vegetables", 40, 25 }, { "Cooking oil", 20, 12 }, { "Spices and sauces", 15, 10 } });
        fullHalf(kottu, "Vegetable Kottu", 850, 550, new Object[][] {
                { "Godamba roti", 250, 150 }, { "Mixed vegetables", 100, 60 }, { "Cooking oil", 20, 12 },
                { "Spices and sauces", 15, 10 } });
        fullHalf(friedRice, "Chicken Fried Rice", 1100, 750, new Object[][] {
                { "Basmati rice", 250, 150 }, { "Chicken", 120, 70 }, { "Eggs", 1, 1 },
                { "Mixed vegetables", 60, 35 }, { "Cooking oil", 25, 15 }, { "Spices and sauces", 10, 6 } });
        fullHalf(friedRice, "Egg Fried Rice", 900, 600, new Object[][] {
                { "Basmati rice", 250, 150 }, { "Eggs", 2, 1 }, { "Mixed vegetables", 60, 35 },
                { "Cooking oil", 25, 15 }, { "Spices and sauces", 10, 6 } });
        fullHalf(friedRice, "Seafood Fried Rice", 1650, 1100, new Object[][] {
                { "Basmati rice", 250, 150 }, { "Prawns", 120, 70 }, { "Eggs", 1, 1 },
                { "Mixed vegetables", 60, 35 }, { "Cooking oil", 25, 15 }, { "Spices and sauces", 12, 8 } });
        fullHalf(noodles, "Chicken Noodles", 1050, 700, new Object[][] {
                { "Egg noodles", 200, 120 }, { "Chicken", 100, 60 }, { "Eggs", 1, 1 },
                { "Mixed vegetables", 60, 35 }, { "Cooking oil", 20, 12 }, { "Spices and sauces", 10, 6 } });
        single(riceCurry, "Chicken Rice & Curry", "Regular", 750, new Object[][] {
                { "Basmati rice", 200 }, { "Chicken", 80 }, { "Mixed vegetables", 80 }, { "Cooking oil", 15 },
                { "Spices and sauces", 15 } });
        single(beverages, "Coca-Cola", "400ml", 250, new Object[][] { { "Coca-Cola 400ml bottle", 1 } });
        single(beverages, "Sprite", "400ml", 250, new Object[][] { { "Sprite 400ml bottle", 1 } });
        single(beverages, "Water Bottle", "500ml", 120, new Object[][] { { "Water bottle 500ml", 1 } });
        single(desserts, "Watalappan", "Regular", 350, new Object[][] { { "Watalappan portion", 1 } });

        for (int i = 1; i <= 10; i++) {
            RestaurantTable t = new RestaurantTable();
            t.setTableNo("T" + i);
            t.setSeats(i >= 9 ? 6 : 4);
            tableRepository.save(t);
        }
        customer("Nimal Perera", "0712345678", "12 Galle Rd, Colombo 3");
        customer("Kamala Silva", "0779876543", "56 Kandy Rd, Kiribathgoda");
        customer("Ruwan Fernando", "0701122334", null);
        log.info("Seeded development sample data (menu, ingredients, tables, suppliers, customers)");
    }

    // ---------- helpers ----------

    private void seedCashier() {
        if (userRepository.existsByUsername("cashier1")) {
            return;
        }
        User cashier = new User();
        cashier.setFullName("Sample Cashier");
        cashier.setUsername("cashier1");
        cashier.setPasswordHash(passwordEncoder.encode("cashier123"));
        cashier.setRole(Role.CASHIER);
        userRepository.save(cashier);
    }

    private Supplier supplier(String name, String phone, String address) {
        Supplier s = new Supplier();
        s.setName(name);
        s.setPhone(phone);
        s.setAddress(address);
        return supplierRepository.save(s);
    }

    private final Map<Supplier, Map<Ingredient, BigDecimal[]>> pending = new HashMap<>();

    private void ingredient(String name, Unit unit, int reorder, int qty, int total, Supplier supplier) {
        Ingredient i = new Ingredient();
        i.setName(name);
        i.setUnit(unit);
        i.setReorderLevel(BigDecimal.valueOf(reorder).setScale(3));
        ingredientRepository.save(i);
        ing.put(name, i);
        pending.computeIfAbsent(supplier, k -> new java.util.LinkedHashMap<>())
                .put(i, new BigDecimal[] { BigDecimal.valueOf(qty).setScale(3), BigDecimal.valueOf(total).setScale(2) });
    }

    /** One purchase per supplier; stock and average cost go through StockService like real purchases. */
    private void receiveAll(User admin, Supplier... suppliers) {
        int n = 1;
        for (Supplier s : suppliers) {
            Purchase p = new Purchase();
            p.setSupplier(s);
            p.setPurchaseDate(LocalDate.now());
            p.setInvoiceNo("OPENING-" + n++);
            p.setCreatedBy(admin);
            BigDecimal sum = BigDecimal.ZERO;
            for (Map.Entry<Ingredient, BigDecimal[]> e : pending.get(s).entrySet()) {
                PurchaseLine line = new PurchaseLine();
                line.setIngredient(e.getKey());
                line.setQuantity(e.getValue()[0]);
                line.setLineTotal(e.getValue()[1]);
                line.setUnitPrice(e.getValue()[1].divide(e.getValue()[0], 4, RoundingMode.HALF_UP));
                p.addLine(line);
                sum = sum.add(e.getValue()[1]);
            }
            p.setTotalAmount(sum);
            purchaseRepository.save(p);
            for (PurchaseLine line : p.getLines()) {
                stockService.receive(line.getIngredient().getId(), line.getQuantity(), line.getUnitPrice(), p.getId(),
                        "Opening stock from " + s.getName(), admin);
            }
        }
    }

    private Category category(String name, int order) {
        Category c = new Category();
        c.setName(name);
        c.setDisplayOrder(order);
        return categoryRepository.save(c);
    }

    private void fullHalf(Category category, String name, int fullPrice, int halfPrice, Object[][] recipe) {
        Item item = item(category, name);
        ItemSize full = size(item, "Full", fullPrice);
        ItemSize half = size(item, "Half", halfPrice);
        for (Object[] r : recipe) {
            full.addRecipeLine(recipeLine((String) r[0], (Integer) r[1]));
            half.addRecipeLine(recipeLine((String) r[0], (Integer) r[2]));
        }
        itemRepository.save(item);
    }

    private void single(Category category, String name, String sizeName, int price, Object[][] recipe) {
        Item item = item(category, name);
        ItemSize size = size(item, sizeName, price);
        for (Object[] r : recipe) {
            size.addRecipeLine(recipeLine((String) r[0], (Integer) r[1]));
        }
        itemRepository.save(item);
    }

    private Item item(Category category, String name) {
        Item item = new Item();
        item.setCategory(category);
        item.setName(name);
        return item;
    }

    private ItemSize size(Item item, String name, int price) {
        ItemSize s = new ItemSize();
        s.setName(name);
        s.setSellingPrice(BigDecimal.valueOf(price).setScale(2));
        item.addSize(s);
        return s;
    }

    private RecipeLine recipeLine(String ingredient, int qty) {
        RecipeLine l = new RecipeLine();
        l.setIngredient(ing.get(ingredient));
        l.setQuantity(BigDecimal.valueOf(qty).setScale(3));
        return l;
    }

    private void customer(String name, String phone, String address) {
        Customer c = new Customer();
        c.setName(name);
        c.setPhone(phone);
        c.setAddress(address);
        customerRepository.save(c);
    }
}
