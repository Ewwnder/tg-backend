package com.tg.avisaai.presentation.dto.ocorrencia;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OcorrenciaAtualizarRequest(

    @NotBlank (message = "O novo status não pode ser nulo")
    String novoStatus,
    
    @NotBlank (message = "A descrição do que foi realizado não pode ser em branco")
    @Size (min=10, message = "A descrição do que foi realizado na atualização deve ter no mínimo 10 caracteres")
    String descricaoAtualizacao

) {

}
