package br.senac.pi.oficio.ui.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateOficioRequest {

    @NotNull(message = "Ano é obrigatório.")
    @Min(value = 1900, message = "Ano mínimo é 1900.")
    @Max(value = 3000, message = "Ano máximo é 3000.")
    private Integer ano;

    @NotBlank(message = "Destinatário é obrigatório.")
    @Size(min = 3, message = "Destinatário deve ter no mínimo 3 caracteres.")
    private String destinatario;

    @NotBlank(message = "Assunto é obrigatório.")
    @Size(min = 10, message = "Assunto deve ter no mínimo 10 caracteres.")
    private String assunto;

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    public String getAssunto() {
        return assunto;
    }

    public void setAssunto(String assunto) {
        this.assunto = assunto;
    }
}
