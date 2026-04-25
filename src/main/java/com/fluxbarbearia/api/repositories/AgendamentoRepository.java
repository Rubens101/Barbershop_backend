package com.fluxbarbearia.api.repositories;

import com.fluxbarbearia.api.models.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    // Busca todos os agendamentos de um usuário específico para mostrar no histórico do App
    List<Agendamento> findByUsuarioId(Long usuarioId);
}