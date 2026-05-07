package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.domain.IntervaloAgendamento;
import com.fluxbarbearia.api.dtos.AgendamentoRequestDTO;
import com.fluxbarbearia.api.dtos.AgendamentoResumoDTO;
import com.fluxbarbearia.api.dtos.AgendamentoResponseDTO;
import com.fluxbarbearia.api.exceptions.EntidadeNaoEncontradaException;
import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.*;
import com.fluxbarbearia.api.repositories.*;
import com.fluxbarbearia.api.services.validacoes.ValidadorAgendamento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AgendamentoService {

    private static final Logger log = LoggerFactory.getLogger(AgendamentoService.class);

    private final AgendamentoRepository agendamentoRepository;
    private final UserRepository userRepository;
    private final ProfissionalRepository profissionalRepository;
    private final ServicoRepository servicoRepository;
    private final UnidadeRepository unidadeRepository;
    private final List<ValidadorAgendamento> validadores;

    public AgendamentoService(
            AgendamentoRepository agendamentoRepository,
            UserRepository userRepository,
            ProfissionalRepository profissionalRepository,
            ServicoRepository servicoRepository,
            UnidadeRepository unidadeRepository,
            List<ValidadorAgendamento> validadores
    ) {
        this.agendamentoRepository = agendamentoRepository;
        this.userRepository = userRepository;
        this.profissionalRepository = profissionalRepository;
        this.servicoRepository = servicoRepository;
        this.unidadeRepository = unidadeRepository;
        this.validadores = validadores;
    }

    @Transactional
    public AgendamentoResponseDTO criarAgendamento(AgendamentoRequestDTO dto, User usuarioAutenticado) {
        User usuario = userRepository.findById(usuarioAutenticado.getId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário", usuarioAutenticado.getId()));

        Servico servico = servicoRepository.findById(dto.servicoId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Serviço", dto.servicoId()));
        Unidade unidade = unidadeRepository.findById(dto.unidadeId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Unidade", dto.unidadeId()));

        Profissional profissional;
        if (dto.profissionalId() == null) {
            profissional = resolverPrimeiroProfissionalLivre(dto.dataHora(), servico);
        } else {
            profissional = profissionalRepository.findById(dto.profissionalId())
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Profissional", dto.profissionalId()));
        }

        garantirCadastroAtivo(profissional, servico, unidade);

        Agendamento agendamento = new Agendamento();
        agendamento.setDataHora(dto.dataHora());
        agendamento.setUsuario(usuario);
        agendamento.setProfissional(profissional);
        agendamento.setServico(servico);
        agendamento.setUnidade(unidade);
        agendamento.setDuracaoMinutosSnapshot(servico.getDuracaoEmMinutos());
        agendamento.setStatus("PENDENTE");

        validadores.forEach(v -> v.validar(agendamento));

        Agendamento salvo = agendamentoRepository.save(agendamento);
        return new AgendamentoResponseDTO(salvo);
    }

    private Profissional resolverPrimeiroProfissionalLivre(LocalDateTime dataHora, Servico servico) {
        int duracao = servico.getDuracaoEmMinutos();
        for (Profissional p : profissionalRepository.findAllByAtivoTrueOrderByNomeAsc()) {
            if (Boolean.FALSE.equals(p.getAtivo())) {
                continue;
            }
            if (sobrepõePausa(p, dataHora, duracao)) {
                continue;
            }
            if (temConflitoAgenda(p.getId(), dataHora, duracao)) {
                continue;
            }
            return p;
        }
        throw new RegraNegocioException("Não há barbeiro disponível neste horário.");
    }

    private boolean sobrepõePausa(Profissional p, LocalDateTime inicio, int durMin) {
        var dia = inicio.toLocalDate();
        LocalDateTime inicioPausa = LocalDateTime.of(dia, p.getPausaAlmocoInicio());
        LocalDateTime fimPausa = LocalDateTime.of(dia, p.getPausaAlmocoFim());
        if (!fimPausa.isAfter(inicioPausa)) {
            return false;
        }
        int minutosPausa = (int) Duration.between(inicioPausa, fimPausa).toMinutes();
        return IntervaloAgendamento.sobrepõe(inicio, durMin, inicioPausa, minutosPausa);
    }

    private boolean temConflitoAgenda(Long profId, LocalDateTime inicio, int duracao) {
        LocalDateTime diaInicio = inicio.toLocalDate().atStartOfDay();
        LocalDateTime diaFim = inicio.toLocalDate().plusDays(1).atStartOfDay();
        for (Agendamento o : agendamentoRepository.findAtivosPorProfissionalNoDia(profId, diaInicio, diaFim)) {
            int d2 = o.getDuracaoMinutosSnapshot() != null ? o.getDuracaoMinutosSnapshot() : 30;
            if (IntervaloAgendamento.sobrepõe(inicio, duracao, o.getDataHora(), d2)) {
                return true;
            }
        }
        return false;
    }

    @Transactional
    public void concluirAgendamento(Long agendamentoId) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Agendamento", agendamentoId));

        if (estaCancelado(agendamento.getStatus())) {
            throw new RegraNegocioException("Não é possível concluir um agendamento cancelado.");
        }

        agendamento.setStatus("CONCLUIDO");

        User usuario = agendamento.getUsuario();
        Integer pontosAtuais = usuario.getPontosFidelidade() != null ? usuario.getPontosFidelidade() : 0;
        usuario.setPontosFidelidade(pontosAtuais + 10);

        userRepository.save(usuario);
        agendamentoRepository.save(agendamento);
    }

    /**
     * Cancelamento: motivo obrigatório; clientes até 1h antes do início são isentos de taxa.
     */
    @Transactional
    public void cancelarAgendamento(Long id, String motivo, User usuarioAutenticado) {
        if (motivo == null || motivo.isBlank()) {
            throw new RegraNegocioException("O motivo do cancelamento é obrigatório.");
        }

        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Agendamento", id));

        boolean ehDono = agendamento.getUsuario().getId().equals(usuarioAutenticado.getId());
        boolean admin = usuarioAutenticado.getPerfil() == PerfilUsuario.ADMIN;

        if (!ehDono && !admin) {
            throw new RegraNegocioException(
                    "Você só pode cancelar os seus próprios agendamentos. Administradores podem cancelar qualquer agendamento.");
        }

        if ("CONCLUIDO".equals(agendamento.getStatus())) {
            throw new RegraNegocioException("Não é possível cancelar um agendamento já concluído.");
        }

        if (estaCancelado(agendamento.getStatus())) {
            throw new RegraNegocioException("Este agendamento já está cancelado.");
        }

        agendamento.setMotivoCancelamento(motivo);

        if (admin) {
            agendamento.setStatus("CANCELADO");
            agendamentoRepository.save(agendamento);
            return;
        }

        LocalDateTime agora = LocalDateTime.now();
        long minutesUntilStart = ChronoUnit.MINUTES.between(agora, agendamento.getDataHora());

        if (minutesUntilStart >= 60) {
            agendamento.setStatus("CANCELADO");
        } else {
            aplicarCancelamentoComTaxaCliente(agendamento);
        }

        agendamentoRepository.save(agendamento);
    }

    private void aplicarCancelamentoComTaxaCliente(Agendamento agendamento) {
        agendamento.setStatus("CANCELADO_COM_TAXA");
        User usuario = userRepository.findById(agendamento.getUsuario().getId()).orElseThrow();
        Servico servico = servicoRepository.findById(agendamento.getServico().getId()).orElseThrow();
        BigDecimal taxa = calcularTaxa(servico.getPreco());
        BigDecimal atual = usuario.getSaldoDevedor() != null ? usuario.getSaldoDevedor() : BigDecimal.ZERO;
        usuario.setSaldoDevedor(atual.add(taxa).setScale(2, RoundingMode.HALF_UP));
        userRepository.save(usuario);
        log.warn(
                "[TAXA CANCELAMENTO TARDIO] agendamentoId={} usuarioId={} valorTaxa={} motivoInformado={}",
                agendamento.getId(),
                usuario.getId(),
                taxa,
                agendamento.getMotivoCancelamento()
        );
    }

    public static BigDecimal calcularTaxa(Double precoServico) {
        double base = precoServico != null ? precoServico : 0d;
        return BigDecimal.valueOf(base * 0.5).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public Page<AgendamentoResumoDTO> listarPorUsuario(Long usuarioId, Pageable pageable) {
        return agendamentoRepository.findResumoByUsuarioId(usuarioId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AgendamentoResumoDTO> listarTodosOrdenadosPorData(Pageable pageable) {
        return agendamentoRepository.findAllResumo(pageable);
    }

    private void garantirCadastroAtivo(Profissional profissional, Servico servico, Unidade unidade) {
        if (Boolean.FALSE.equals(profissional.getAtivo())) {
            throw new RegraNegocioException("Este profissional não está disponível para novos agendamentos.");
        }
        if (Boolean.FALSE.equals(servico.getAtivo())) {
            throw new RegraNegocioException("Este serviço não está disponível para novos agendamentos.");
        }
        if (Boolean.FALSE.equals(unidade.getAtivo())) {
            throw new RegraNegocioException("Esta unidade não está disponível para novos agendamentos.");
        }
    }

    private static boolean estaCancelado(String status) {
        return "CANCELADO".equals(status)
                || "CANCELADO_POR_ATRASO".equals(status)
                || "CANCELADO_COM_TAXA".equals(status);
    }
}
