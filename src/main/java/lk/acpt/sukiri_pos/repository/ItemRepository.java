package lk.acpt.sukiri_pos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lk.acpt.sukiri_pos.entity.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {

    boolean existsByCategoryId(Long categoryId);

    boolean existsByCategoryIdAndNameIgnoreCase(Long categoryId, String name);

    boolean existsByCategoryIdAndNameIgnoreCaseAndIdNot(Long categoryId, String name, Long id);

    @EntityGraph(attributePaths = { "category" })
    @Query("""
            select i from Item i
            where (:categoryId is null or i.category.id = :categoryId)
              and (:search is null or lower(i.name) like lower(concat('%', :search, '%')))
              and (:activeOnly = false or i.active = true)
            order by i.category.displayOrder, i.category.name, i.name
            """)
    List<Item> search(@Param("categoryId") Long categoryId, @Param("search") String search,
            @Param("activeOnly") boolean activeOnly);
}
