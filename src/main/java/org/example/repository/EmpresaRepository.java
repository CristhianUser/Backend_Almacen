package org.example.repository;

import org.example.entity.EmpresaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmpresaRepository extends JpaRepository<EmpresaEntity, Long>{
    Optional<EmpresaEntity> findByNomEmpresa(String nombre);
}
