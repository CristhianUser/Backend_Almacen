package org.example.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InformeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private EstadoInforme estadoInforme;
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private PersonaEntity personaEntity;
    @ManyToOne
    @JoinColumn(name = "producto_id")
    private ProductoEntity productoEntity;
    private String motivo;
    private Date fechaInforme;
    private String descripcion;
    private Date fechaSolucion;
    private String solucion;
}
