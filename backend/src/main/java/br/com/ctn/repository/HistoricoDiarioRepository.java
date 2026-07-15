package br.com.ctn.repository;

import br.com.ctn.domain.HistoricoDiario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoricoDiarioRepository extends JpaRepository<HistoricoDiario, Long> {
    List<HistoricoDiario> findAllByDiarioIdOrderByCreatedAtDesc(Long diarioId);
}
