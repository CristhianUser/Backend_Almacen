package org.example.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ObservacionEntity {
    @Id
    private Long id;
    @OneToOne
    @MapsId
    @JoinColumn(name = "informe_id")
    private InformeEntity informeEntity;
    private String descripcion;
    private String recomendaciones;
}
