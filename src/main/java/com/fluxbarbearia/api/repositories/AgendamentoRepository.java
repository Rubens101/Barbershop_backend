package com.fluxbarbearia.api.repositories;

import com.fluxbarbearia.api.dtos.AgendamentoResumoDTO;
import com.fluxbarbearia.api.models.Agendamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    @Query("SELECT a FROM Agendamento a WHERE a.profissional.id = :profId "
            + "AND a.status NOT IN ('CANCELADO', 'CANCELADO_POR_ATRASO', 'CANCELADO_COM_TAXA') "
            + "AND a.dataHora >= :diaInicio AND a.dataHora < :diaFim")
    List<Agendamento> findAtivosPorProfissionalNoDia(
            @Param("profId") Long profId,
            @Param("diaInicio") LocalDateTime diaInicio,
            @Param("diaFim") LocalDateTime diaFim);

    List<Agendamento> findByStatusAndDataHoraBefore(String status, LocalDateTime limite);

    long countByUsuario_Id(Long usuarioId);

    long countByProfissional_Id(Long profissionalId);

    long countByServico_Id(Long servicoId);

    long countByUnidade_Id(Long unidadeId);

    @Query(
            value = "SELECT new com.fluxbarbearia.api.dtos.AgendamentoResumoDTO("
                    + "a.id, a.dataHora, a.status, u.nome, p.nome, s.nome, s.preco) "
                    + "FROM Agendamento a JOIN a.usuario u JOIN a.profissional p JOIN a.servico s "
                    + "WHERE a.usuario.id = :usuarioId",
            countQuery = "SELECT count(a) FROM Agendamento a WHERE a.usuario.id = :usuarioId"
    )
    Page<AgendamentoResumoDTO> findResumoByUsuarioId(@Param("usuarioId") Long usuarioId, Pageable pageable);

    @Query(
            value = "SELECT new com.fluxbarbearia.api.dtos.AgendamentoResumoDTO("
                    + "a.id, a.dataHora, a.status, u.nome, p.nome, s.nome, s.preco) "
                    + "FROM Agendamento a JOIN a.usuario u JOIN a.profissional p JOIN a.servico s",
            countQuery = "SELECT count(a) FROM Agendamento a"
    )
    Page<AgendamentoResumoDTO> findAllResumo(Pageable pageable);

    @Query("SELECT a FROM Agendamento a WHERE a.status = 'PENDENTE' "
            + "AND a.dataHora > :agora AND a.dataHora <= :ate")
    List<Agendamento> findPendentesProximos(@Param("agora") LocalDateTime agora, @Param("ate") LocalDateTime ate);
}
