package org.example.repository;

import org.example.entity.InformeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InformeRepository extends JpaRepository<InformeEntity, Long>{
    List<InformeEntity> findByPersonaEntityId(Long id);
    List<InformeEntity> findAllByOrderByIdAsc();}
