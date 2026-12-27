package br.com.daniela.bellamassa.reserva.infrastructure.persistence.repository;

import br.com.daniela.bellamassa.reserva.infrastructure.persistence.entity.ReservaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReservaRepository extends JpaRepository<ReservaEntity, UUID> {
}