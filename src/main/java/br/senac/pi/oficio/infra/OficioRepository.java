package br.senac.pi.oficio.infra;

import br.senac.pi.oficio.domain.Oficio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OficioRepository extends JpaRepository<Oficio, Long> { }
