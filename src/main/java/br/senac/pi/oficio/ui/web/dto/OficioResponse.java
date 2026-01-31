package br.senac.pi.oficio.ui.web.dto;

import br.senac.pi.oficio.domain.Oficio;
import java.time.OffsetDateTime;

public class OficioResponse {
    public Long id;
    public Integer ano;
    public Integer sequencia;
    public String numero;
    public String assunto;
    public String destinatario;
    public OffsetDateTime criadoEm;

    public static OficioResponse from(Oficio o){
        var r = new OficioResponse();
        r.id = o.getId();
        r.ano = o.getAno();
        r.sequencia = o.getSequencia();
        r.numero = o.getNumero();
        r.assunto = o.getAssunto();
        r.destinatario = o.getDestinatario();
        r.criadoEm = o.getCriadoEm();
        return r;
    }
}
