package org.example.repository;

import org.example.entity.ProductoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<ProductoEntity, Long> {
    Optional<ProductoEntity> findByNombre(String nombre);
    List<ProductoEntity> findAllByOrderByIdAsc();
    List<ProductoEntity> findByPersonaEntityId(Long id);
    List<ProductoEntity> findByPersonaEntityNombresContainingIgnoreCaseOrPersonaEntityApellidosContainingIgnoreCaseOrNombreContainingIgnoreCaseOrderByIdAsc(
            String nombres,
            String apellidos,
            String nombreProducto
    );
}
