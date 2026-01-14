package org.example.repository;

import org.example.entity.HistorialEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialRepository extends JpaRepository<HistorialEntity, Long> {
    List<HistorialEntity> findByProductoEntityId(Long id);
}
