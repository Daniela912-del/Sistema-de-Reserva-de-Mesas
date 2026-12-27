package br.com.daniela.bellamassa.reserva.application;

import br.com.daniela.bellamassa.reserva.domain.Cliente;
import br.com.daniela.bellamassa.reserva.domain.HorarioFuncionamento;
import br.com.daniela.bellamassa.reserva.domain.Reserva;
import br.com.daniela.bellamassa.reserva.infrastructure.persistence.entity.ClienteEntity;
import br.com.daniela.bellamassa.reserva.infrastructure.persistence.entity.ReservaEntity;
import br.com.daniela.bellamassa.reserva.infrastructure.persistence.repository.ClienteRepository;
import br.com.daniela.bellamassa.reserva.infrastructure.persistence.repository.ReservaRepository;
import br.com.daniela.bellamassa.reserva.presentation.dto.FuncionarioReservaResponse;
import br.com.daniela.bellamassa.reserva.presentation.dto.ReservaRequest;
import br.com.daniela.bellamassa.reserva.presentation.dto.ReservaResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Service
public class ReservaService {

    private static final Pattern EMAIL_VALIDO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final DateTimeFormatter FORMATO_HORARIO = DateTimeFormatter.ofPattern("HH:mm");

    private final ClienteRepository clienteRepository;
    private final ReservaRepository reservaRepository;

    public ReservaService(ClienteRepository clienteRepository, ReservaRepository reservaRepository) {
        this.clienteRepository = clienteRepository;
        this.reservaRepository = reservaRepository;
    }

    @Transactional
    public ReservaResponse criar(ReservaRequest request) {
        if (request == null) {
            throw erro("Preencha os dados da reserva.");
        }
        validarTexto(request.nome(), 150, "Informe seu nome.");
        if (request.email() == null || request.email().length() > 254
                || !EMAIL_VALIDO.matcher(request.email()).matches()) {
            throw erro("Informe um e-mail válido.");
        }
        if (request.celular() == null || request.celular().length() > 30
                || request.celular().replaceAll("\\D", "").length() < 8) {
            throw erro("Informe um celular válido com DDD.");
        }
        if (request.data() == null || request.data().isBefore(LocalDate.now())) {
            throw erro("Escolha uma data de hoje em diante.");
        }
        if (request.horario() == null) {
            throw erro("Escolha um horário disponível.");
        }

        Cliente cliente;
        Reserva reserva;
        try {
            cliente = new Cliente(request.nome().trim(), request.email().trim(), request.celular().trim());
            reserva = new Reserva(cliente, request.data(), request.horario());
        } catch (IllegalArgumentException exception) {
            throw erro("O horário escolhido está fora do funcionamento da casa.");
        }
        String horarioFormatado = FORMATO_HORARIO.format(reserva.getHorario());
        if (reserva.getHorario().getSecond() != 0 || reserva.getHorario().getNano() != 0) {
            throw erro("Escolha um dos horários disponíveis para a data.");
        }
        if (reservaRepository.existsByDataAndHorario(reserva.getData(), reserva.getHorario())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse horário já foi reservado. Escolha outro horário.");
        }
        if (!horarios(reserva.getData()).contains(horarioFormatado)) {
            throw erro("Escolha um dos horários disponíveis para a data.");
        }

        ClienteEntity clienteEntity = new ClienteEntity(
                cliente.getId().id(), cliente.getNome(), cliente.getEmail(), cliente.getCelular());
        clienteRepository.save(clienteEntity);
        reservaRepository.save(new ReservaEntity(
                reserva.getId(), clienteEntity, reserva.getData(), reserva.getHorario()));

        return new ReservaResponse(reserva.getId(), reserva.getData(), horarioFormatado);
    }

    public List<String> horarios(LocalDate data) {
        if (data == null || data.isBefore(LocalDate.now())) {
            throw erro("Escolha uma data de hoje em diante.");
        }
        LocalTime abertura = HorarioFuncionamento.abertura();
        LocalTime fechamento = HorarioFuncionamento.fechamento(data.getDayOfWeek());
        LocalDate hoje = LocalDate.now();
        LocalTime agora = LocalTime.now();
        Set<LocalTime> horariosReservados = new HashSet<>(reservaRepository.findHorariosReservados(data));
        return Stream.iterate(abertura, horario -> horario.plusMinutes(30))
                .takeWhile(horario -> horario.isBefore(fechamento))
                .filter(horario -> !data.equals(hoje) || horario.isAfter(agora))
                .filter(horario -> !horariosReservados.contains(horario))
                .map(FORMATO_HORARIO::format)
                .toList();
    }

    public List<FuncionarioReservaResponse> reservasDaData(LocalDate data) {
        return reservaRepository.findReservasParaFuncionarioPorData(data);
    }

    private void validarTexto(String valor, int tamanhoMaximo, String mensagem) {
        if (valor == null || valor.isBlank() || valor.trim().length() > tamanhoMaximo) {
            throw erro(mensagem);
        }
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }
}