package org.example.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class HistorialEntity {
    @Id
    private Long id;
    @MapsId
    @OneToOne
    @JoinColumn(name = "producto_id")
    private ProductoEntity productoEntity;

}
