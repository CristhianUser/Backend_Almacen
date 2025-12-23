package org.example.repository;

import org.example.entity.ObservacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObservacionRepository extends JpaRepository<ObservacionEntity, Long> {
}
