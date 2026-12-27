package br.com.daniela.bellamassa.reserva.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "reserva")
public class ReservaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;

    @Column(name = "data", nullable = false)
    private LocalDate data;

    @Column(nullable = false)
    private LocalTime horario;

    protected ReservaEntity() {
    }

    public ReservaEntity(UUID id, ClienteEntity cliente, LocalDate data, LocalTime horario) {
        this.id = id;
        this.cliente = cliente;
        this.data = data;
        this.horario = horario;
    }
}