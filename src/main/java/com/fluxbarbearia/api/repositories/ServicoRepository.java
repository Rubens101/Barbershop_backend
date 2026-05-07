package com.fluxbarbearia.api.repositories;

import com.fluxbarbearia.api.models.Servico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServicoRepository extends JpaRepository<Servico, Long> {

    List<Servico> findAllByAtivoTrueOrderByNomeAsc();
}
