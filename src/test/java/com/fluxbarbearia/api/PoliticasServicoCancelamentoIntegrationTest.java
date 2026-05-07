package com.fluxbarbearia.api;

import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.*;
import com.fluxbarbearia.api.repositories.AgendamentoRepository;
import com.fluxbarbearia.api.repositories.ProfissionalRepository;
import com.fluxbarbearia.api.repositories.ServicoRepository;
import com.fluxbarbearia.api.repositories.UnidadeRepository;
import com.fluxbarbearia.api.repositories.UserRepository;
import com.fluxbarbearia.api.services.AgendamentoService;
import com.fluxbarbearia.api.services.ServicoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PoliticasServicoCancelamentoIntegrationTest {

    @Autowired
    private ServicoService servicoService;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Autowired
    private ProfissionalRepository profissionalRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private AgendamentoService agendamentoService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void teste_a_desativaServicoMesmoComAgendamento_semErro_integridadeSoftDelete() {
        Unidade unidade = new Unidade();
        unidade.setNome("Unidade teste exclusão serviço");
        unidade.setEndereco("Rua A");
        unidade = unidadeRepository.save(unidade);

        Servico servico = new Servico();
        servico.setNome("Corte teste exclusão serviço");
        servico.setDescricao("Teste política exclusão.");
        servico.setPreco(80.0);
        servico.setDuracaoEmMinutos(30);
        servico = servicoRepository.save(servico);

        Profissional profissional = new Profissional();
        profissional.setNome("Barbeiro teste exclusão");
        profissional = profissionalRepository.save(profissional);

        User cliente = new User();
        cliente.setNome("Cliente teste exclusão serviço");
        cliente.setEmail("cliente_servico_exclude_" + System.nanoTime() + "@test.local");
        cliente.setSenha(passwordEncoder.encode("senha"));
        cliente.setPerfil(PerfilUsuario.CLIENTE);
        cliente.setAtivo(true);
        cliente = userRepository.save(cliente);

        Agendamento ag = new Agendamento();
        ag.setDataHora(LocalDateTime.of(2099, 6, 3, 9, 30));
        ag.setUsuario(cliente);
        ag.setProfissional(profissional);
        ag.setServico(servico);
        ag.setUnidade(unidade);
        ag.setStatus("PENDENTE");
        ag.setDuracaoMinutosSnapshot(30);
        agendamentoRepository.save(ag);

        final Long servicoId = servico.getId();
        assertDoesNotThrow(() -> servicoService.desativar(servicoId));

        Servico apos = servicoRepository.findById(servicoId).orElseThrow();
        assertFalse(apos.getAtivo());
        assertEquals(1, agendamentoRepository.countByServico_Id(servicoId),
                "O agendamento deve permanecer vinculado ao serviço após exclusão lógica.");
    }

    @Test
    void teste_b_cancelamentoComMenosDeUmaHora_aplicaStatusETaxa() {
        Unidade unidade = new Unidade();
        unidade.setNome("Unidade teste cancelamento");
        unidade.setEndereco("Rua B");
        unidade = unidadeRepository.save(unidade);

        Servico servico = new Servico();
        servico.setNome("Corte teste cancelamento");
        servico.setDescricao("Teste política cancelamento tardio.");
        servico.setPreco(100.0);
        servico.setDuracaoEmMinutos(30);
        servico = servicoRepository.save(servico);

        Profissional profissional = new Profissional();
        profissional.setNome("Barbeiro teste cancelamento");
        profissional = profissionalRepository.save(profissional);

        User cliente = new User();
        cliente.setNome("Cliente teste cancelamento");
        cliente.setEmail("cliente_cancel_" + System.nanoTime() + "@test.local");
        cliente.setSenha(passwordEncoder.encode("senha"));
        cliente.setPerfil(PerfilUsuario.CLIENTE);
        cliente.setSaldoDevedor(BigDecimal.ZERO);
        cliente.setAtivo(true);
        cliente = userRepository.save(cliente);

        LocalDateTime inicio = LocalDateTime.now().plusMinutes(30);
        Agendamento ag = new Agendamento();
        ag.setDataHora(inicio);
        ag.setUsuario(cliente);
        ag.setProfissional(profissional);
        ag.setServico(servico);
        ag.setUnidade(unidade);
        ag.setStatus("PENDENTE");
        ag.setDuracaoMinutosSnapshot(30);
        ag = agendamentoRepository.save(ag);

        agendamentoService.cancelarAgendamento(
                ag.getId(),
                "Preciso mudar última hora",
                cliente);

        Agendamento recarregado = agendamentoRepository.findById(ag.getId()).orElseThrow();
        assertEquals("CANCELADO_COM_TAXA", recarregado.getStatus());

        BigDecimal esperadoTaxa = BigDecimal.valueOf(50.00).setScale(2, RoundingMode.HALF_UP);

        User clientePos = userRepository.findById(cliente.getId()).orElseThrow();
        assertEquals(0, clientePos.getSaldoDevedor().compareTo(esperadoTaxa),
                "Saldo devedor deveria acumular 50% do preço do serviço.");
    }

    @Test
    void cancelamentoSemMotivo_lanca422() {
        Unidade unidade = new Unidade();
        unidade.setNome("U");
        unidade.setEndereco("E");
        unidade = unidadeRepository.save(unidade);

        Servico servico = new Servico();
        servico.setNome("S");
        servico.setDescricao("D");
        servico.setPreco(40.0);
        servico.setDuracaoEmMinutos(30);
        servico = servicoRepository.save(servico);

        Profissional profissional = new Profissional();
        profissional.setNome("P");
        profissional = profissionalRepository.save(profissional);

        User cliente = new User();
        cliente.setNome("C");
        cliente.setEmail("c_" + System.nanoTime() + "@t.loc");
        cliente.setSenha(passwordEncoder.encode("s"));
        cliente.setPerfil(PerfilUsuario.CLIENTE);
        cliente.setAtivo(true);
        cliente = userRepository.save(cliente);

        Agendamento ag = new Agendamento();
        ag.setDataHora(LocalDateTime.now().plusHours(3));
        ag.setUsuario(cliente);
        ag.setProfissional(profissional);
        ag.setServico(servico);
        ag.setUnidade(unidade);
        ag.setStatus("PENDENTE");
        ag.setDuracaoMinutosSnapshot(30);
        ag = agendamentoRepository.save(ag);

        final Long agId = ag.getId();
        final User clienteRef = cliente;

        assertThrows(RegraNegocioException.class,
                () -> agendamentoService.cancelarAgendamento(agId, "", clienteRef));
        assertThrows(RegraNegocioException.class,
                () -> agendamentoService.cancelarAgendamento(agId, null, clienteRef));
    }
}
