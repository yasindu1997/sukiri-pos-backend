package lk.acpt.sukiri_pos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import lk.acpt.sukiri_pos.entity.RestaurantTable;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {

    boolean existsByTableNoIgnoreCase(String tableNo);

    boolean existsByTableNoIgnoreCaseAndIdNot(String tableNo, Long id);

    List<RestaurantTable> findAllByOrderByTableNoAsc();
}
