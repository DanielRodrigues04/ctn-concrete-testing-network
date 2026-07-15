package br.com.ctn.repository;

import br.com.ctn.domain.CorpoDeProva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CorpoDeProvaRepository
        extends JpaRepository<CorpoDeProva, Long>, JpaSpecificationExecutor<CorpoDeProva> {
}
