package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.exceptions.EntidadeNaoEncontradaException;
import com.fluxbarbearia.api.models.Agendamento;
import com.fluxbarbearia.api.models.Servico;
import com.fluxbarbearia.api.models.User;
import com.fluxbarbearia.api.repositories.AgendamentoRepository;
import com.fluxbarbearia.api.repositories.ServicoRepository;
import com.fluxbarbearia.api.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rotinas periódicas: lembretes antes do horário e marcação como no-show com taxa quando aplicável.
 */
@Service
@Profile("!test")
public class AgendamentoTaskService {

    private static final Logger log = LoggerFactory.getLogger(AgendamentoTaskService.class);

    private final AgendamentoRepository agendamentoRepository;

    private final UserRepository userRepository;

    private final ServicoRepository servicoRepository;

    /** Evita repetir o mesmo marco de lembrete (30, 20, 10 min) para o mesmo agendamento. */
    private final ConcurrentHashMap<Long, Set<Integer>> lembretesPorAgendamento = new ConcurrentHashMap<>();

    public AgendamentoTaskService(
            AgendamentoRepository agendamentoRepository,
            UserRepository userRepository,
            ServicoRepository servicoRepository
    ) {
        this.agendamentoRepository = agendamentoRepository;
        this.userRepository = userRepository;
        this.servicoRepository = servicoRepository;
    }

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void executarRotinasAgendamento() {
        processarLembretes();
        processarNoShowOuAtraso();
    }

    private void processarLembretes() {
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime ate = agora.plusMinutes(30);
        List<Agendamento> candidatos = agendamentoRepository.findPendentesProximos(agora, ate);

        var idsAtivos = candidatos.stream().map(Agendamento::getId).collect(java.util.stream.Collectors.toSet());
        lembretesPorAgendamento.keySet().removeIf(id -> !idsAtivos.contains(id));

        for (Agendamento a : candidatos) {
            long minutosRestantes = ChronoUnit.MINUTES.between(agora, a.getDataHora());
            Set<Integer> marcosEnviados = lembretesPorAgendamento.computeIfAbsent(
                    a.getId(), k -> ConcurrentHashMap.newKeySet());

            if (minutosRestantes >= 29 && minutosRestantes <= 30 && marcosEnviados.add(30)) {
                emitirLembreteSimulado(a, 30);
            } else if (minutosRestantes >= 19 && minutosRestantes <= 20 && marcosEnviados.add(20)) {
                emitirLembreteSimulado(a, 20);
            } else if (minutosRestantes >= 9 && minutosRestantes <= 10 && marcosEnviados.add(10)) {
                emitirLembreteSimulado(a, 10);
            }
        }
    }

    private void emitirLembreteSimulado(Agendamento a, int marcoMinutos) {
        String cliente = a.getUsuario() != null ? a.getUsuario().getNome() : "?";
        log.info(
                "[NOTIFICAÇÃO SIMULADA] Lembrete {} min antes | agendamentoId={} | cliente={} | início={}",
                marcoMinutos,
                a.getId(),
                cliente,
                a.getDataHora()
        );
    }

    private void processarNoShowOuAtraso() {
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime limite = agora.minusMinutes(30);
        List<Agendamento> atrasados = agendamentoRepository.findByStatusAndDataHoraBefore("PENDENTE", limite);
        int contador = 0;
        for (Agendamento a : atrasados) {
            marcarCanceladoComTaxaInterno(a, "Cliente não compareceu (marcação automática)");
            contador++;
        }
        if (contador > 0) {
            log.warn("[AUTOMAÇÃO] {} agendamento(s) PENDENTE(s) com início antes de {} tratado(s) como no-show/taxa (CANCELADO_COM_TAXA).",
                    contador, limite);
        }
    }

    /**
     * Efeitos colaterais esperados pela política: status + débito de 50% do preço atual do serviço.
     */
    private void marcarCanceladoComTaxaInterno(Agendamento a, String motivo) {
        a.setMotivoCancelamento(motivo);
        a.setStatus("CANCELADO_COM_TAXA");

        User usuario = userRepository.findById(a.getUsuario().getId()).orElseThrow();
        Servico servico = servicoRepository.findById(a.getServico().getId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Serviço", a.getServico().getId()));

        double base = servico.getPreco() != null ? servico.getPreco() : 0d;
        BigDecimal taxa = BigDecimal.valueOf(base * 0.5).setScale(2, RoundingMode.HALF_UP);

        BigDecimal atual = usuario.getSaldoDevedor() != null ? usuario.getSaldoDevedor() : BigDecimal.ZERO;
        usuario.setSaldoDevedor(atual.add(taxa).setScale(2, RoundingMode.HALF_UP));

        log.warn("[TAXA NO-SHOW] agendamentoId={} usuarioId={} valorTaxa={} motivo={}",
                a.getId(), usuario.getId(), taxa, motivo);

        userRepository.save(usuario);
        agendamentoRepository.save(a);
    }
}
