package br.com.ctn.repository;

import br.com.ctn.domain.DiarioAmbiental;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiarioRepository extends JpaRepository<DiarioAmbiental, Long> {
    Optional<DiarioAmbiental> findByDataRegistro(LocalDate data);

    boolean existsByDataRegistroAndIdNot(LocalDate data, Long id);
}
