package org.example.repository;

import org.example.entity.Estado;
import org.example.entity.ProductoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<ProductoEntity, Long> {
    Optional<ProductoEntity> findByNombre(String nombre);
    List<ProductoEntity> findAllByOrderByIdAsc();
    List<ProductoEntity> findByPersonaEntityIdOrderByIdAsc(Long id);
    List<ProductoEntity> findByPersonaEntityNombresContainingIgnoreCaseOrPersonaEntityApellidoPaternoContainingIgnoreCaseOrOrPersonaEntityApellidoMaternoContainingIgnoreCaseOrNombreContainingIgnoreCaseOrderByIdAsc(
            String nombres,
            String apellidoPaterno,
            String apellidoMaterno,
            String nombreProducto
    );
    @Modifying
    @Transactional
    @Query("UPDATE ProductoEntity p SET p.estado = :nuevoEstado WHERE p.id = :id")
    void updateEstadoOnly(@Param("id") Long id, @Param("nuevoEstado") Estado nuevoEstado);
}
