package br.senac.pi.oficio.application;

import br.senac.pi.oficio.domain.Oficio;
import br.senac.pi.oficio.domain.OficioCounter;
import br.senac.pi.oficio.infra.OficioCounterRepository;
import br.senac.pi.oficio.infra.OficioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GenerateOficioService {

    private final OficioRepository oficioRepository;
    private final OficioCounterRepository counterRepository;

    public GenerateOficioService(OficioRepository oficioRepository, OficioCounterRepository counterRepository) {
        this.oficioRepository = oficioRepository;
        this.counterRepository = counterRepository;
    }

    @Transactional
    public Oficio generate(Integer ano, String assunto, String destinatario) {
        validateCreate(ano, assunto, destinatario);

        OficioCounter counter = counterRepository.findByAnoForUpdate(ano)
                .orElseGet(() -> new OficioCounter(ano, 0));

        int nextSeq = counter.getLastSeq() + 1;
        counter.setLastSeq(nextSeq);
        counterRepository.save(counter);

        Oficio o = new Oficio();
        o.setAno(ano);
        o.setSequencia(nextSeq);
        o.setNumero(String.format("%04d/%d", nextSeq, ano));
        o.setAssunto(assunto.trim());
        o.setDestinatario(destinatario.trim());

        return oficioRepository.save(o);
    }

    private void validateCreate(Integer ano, String assunto, String destinatario) {
        if (ano == null || ano < 1900 || ano > 3000) throw new IllegalArgumentException("Ano inválido.");
        if (assunto == null || assunto.trim().isEmpty()) throw new IllegalArgumentException("Assunto é obrigatório.");
        if (destinatario == null || destinatario.trim().isEmpty()) throw new IllegalArgumentException("Destinatário é obrigatório.");
    }
}
