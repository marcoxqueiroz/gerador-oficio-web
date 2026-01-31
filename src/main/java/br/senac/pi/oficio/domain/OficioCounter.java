package br.senac.pi.oficio.domain;

import jakarta.persistence.*;

@Entity
@Table(name="oficio_counter")
public class OficioCounter {

    @Id
    private Integer ano;

    @Column(nullable=false)
    private Integer lastSeq;

    public OficioCounter() {}
    public OficioCounter(Integer ano, Integer lastSeq) {
        this.ano = ano;
        this.lastSeq = lastSeq;
    }

    public Integer getAno() { return ano; }
    public Integer getLastSeq() { return lastSeq; }
    public void setLastSeq(Integer lastSeq) { this.lastSeq = lastSeq; }
}
