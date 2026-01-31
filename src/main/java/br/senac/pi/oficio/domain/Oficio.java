package br.senac.pi.oficio.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "oficio",
       uniqueConstraints = {
           @UniqueConstraint(name="uk_oficio_numero", columnNames = {"numero"}),
           @UniqueConstraint(name="uk_oficio_ano_seq", columnNames = {"ano","sequencia"})
       })
public class Oficio {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private Integer ano;

    @Column(nullable=false)
    private Integer sequencia;

    @Column(nullable=false, length=9)
    private String numero; // 0001/2026

    @Column(nullable=false, length=120)
    private String assunto;

    @Column(nullable=false, length=80)
    private String destinatario;

    @Column(nullable=false)
    private OffsetDateTime criadoEm;

    @PrePersist
    void onCreate(){ criadoEm = OffsetDateTime.now(); }

    public Long getId() { return id; }
    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }
    public Integer getSequencia() { return sequencia; }
    public void setSequencia(Integer sequencia) { this.sequencia = sequencia; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getAssunto() { return assunto; }
    public void setAssunto(String assunto) { this.assunto = assunto; }
    public String getDestinatario() { return destinatario; }
    public void setDestinatario(String destinatario) { this.destinatario = destinatario; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
}
