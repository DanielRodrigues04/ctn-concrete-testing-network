package br.com.ctn.repository;

import br.com.ctn.domain.ParametroResistencia;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParametroResistenciaRepository extends JpaRepository<ParametroResistencia, Long> {
    Optional<ParametroResistencia> findFirstByAtivoTrueAndPadraoTrueOrderByVersaoConfiguracaoDesc();
    List<ParametroResistencia> findAllByOrderByCreatedAtDesc();
    boolean existsByPadraoTrueAndAtivoTrueAndIdNot(Long id);
}
