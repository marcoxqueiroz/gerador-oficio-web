package br.senac.pi.oficio.ui.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateOficioRequest {

  @NotBlank(message = "Destinatário é obrigatório.")
  @Size(min = 3, message = "Destinatário deve ter no mínimo 3 caracteres.")
  private String destinatario;

  @NotBlank(message = "Assunto é obrigatório.")
  @Size(min = 10, message = "Assunto deve ter no mínimo 10 caracteres.")
  private String assunto;

  public String getDestinatario() { return destinatario; }
  public void setDestinatario(String destinatario) { this.destinatario = destinatario; }

  public String getAssunto() { return assunto; }
  public void setAssunto(String assunto) { this.assunto = assunto; }
}
