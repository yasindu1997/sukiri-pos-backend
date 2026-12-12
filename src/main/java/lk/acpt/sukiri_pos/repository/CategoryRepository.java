package lk.acpt.sukiri_pos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import lk.acpt.sukiri_pos.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Category> findAllByOrderByDisplayOrderAscNameAsc();

    List<Category> findByActiveTrueOrderByDisplayOrderAscNameAsc();
}
