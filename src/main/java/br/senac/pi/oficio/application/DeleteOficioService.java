package br.senac.pi.oficio.application;

import br.senac.pi.oficio.infra.OficioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteOficioService {

    private final OficioRepository repo;

    public DeleteOficioService(OficioRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new IllegalArgumentException("Ofício não encontrado.");
        repo.deleteById(id);
    }
}
