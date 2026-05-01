package com.fluxbarbearia.api.repositories;

import com.fluxbarbearia.api.models.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    @Query("SELECT a FROM Agendamento a WHERE a.profissional.id = :profId " +
           "AND a.status <> 'CANCELADO' " +
           "AND a.dataHora BETWEEN :inicio AND :fim")
    Optional<Agendamento> verificarConflito(
        @Param("profId") Long profId, 
        @Param("inicio") LocalDateTime inicio, 
        @Param("fim") LocalDateTime fim
    );

    List<Agendamento> findByUsuarioId(Long usuarioId);
}