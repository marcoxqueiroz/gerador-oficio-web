package br.senac.pi.oficio.infra;

import br.senac.pi.oficio.domain.OficioCounter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OficioCounterRepository extends JpaRepository<OficioCounter, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from OficioCounter c where c.ano = :ano")
    Optional<OficioCounter> findByAnoForUpdate(@Param("ano") Integer ano);
}
