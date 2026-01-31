package br.senac.pi.oficio.application;

import br.senac.pi.oficio.domain.Oficio;
import br.senac.pi.oficio.infra.OficioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateOficioService {

    private final OficioRepository repo;

    public UpdateOficioService(OficioRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Oficio update(Long id, String assunto, String destinatario) {
        if (assunto == null || assunto.trim().isEmpty()) throw new IllegalArgumentException("Assunto é obrigatório.");
        if (destinatario == null || destinatario.trim().isEmpty()) throw new IllegalArgumentException("Destinatário é obrigatório.");

        Oficio o = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Ofício não encontrado."));

        // Regra: NÃO pode alterar número/ano/sequência
        o.setAssunto(assunto.trim());
        o.setDestinatario(destinatario.trim());

        return repo.save(o);
    }
}
