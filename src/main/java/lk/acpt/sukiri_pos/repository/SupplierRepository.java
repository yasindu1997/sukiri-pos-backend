package lk.acpt.sukiri_pos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import lk.acpt.sukiri_pos.entity.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    List<Supplier> findAllByOrderByNameAsc();
}
