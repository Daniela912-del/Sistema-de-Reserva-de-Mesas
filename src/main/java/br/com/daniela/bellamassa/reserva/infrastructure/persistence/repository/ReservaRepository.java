package br.com.daniela.bellamassa.reserva.infrastructure.persistence.repository;

import br.com.daniela.bellamassa.reserva.infrastructure.persistence.entity.ReservaEntity;
import br.com.daniela.bellamassa.reserva.presentation.dto.FuncionarioReservaResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface ReservaRepository extends JpaRepository<ReservaEntity, UUID> {

    boolean existsByDataAndHorario(LocalDate data, LocalTime horario);

    @Query("select reserva.horario from ReservaEntity reserva where reserva.data = :data")
    List<LocalTime> findHorariosReservados(@Param("data") LocalDate data);

    @Query("select new br.com.daniela.bellamassa.reserva.presentation.dto.FuncionarioReservaResponse(" +
            "reserva.id, cliente.nome, cliente.email, cliente.celular, reserva.data, reserva.horario) " +
            "from ReservaEntity reserva join reserva.cliente cliente " +
            "where reserva.data = :data order by reserva.horario")
    List<FuncionarioReservaResponse> findReservasParaFuncionarioPorData(@Param("data") LocalDate data);
}