package com.medicare.store.repository;

import com.medicare.store.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByCategoryId(Long categoryId);
    List<Medicine> findByNameContainingIgnoreCase(String name);
}
