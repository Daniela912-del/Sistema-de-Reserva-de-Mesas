package br.com.daniela.bellamassa.reserva.infrastructure.persistence.repository;

import br.com.daniela.bellamassa.reserva.infrastructure.persistence.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClienteRepository extends JpaRepository<ClienteEntity, UUID> {
}