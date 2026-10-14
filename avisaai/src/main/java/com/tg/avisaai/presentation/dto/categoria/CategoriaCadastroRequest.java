package com.tg.avisaai.presentation.dto.categoria;

import org.springframework.context.annotation.Description;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema (description = "DTO de cadastro de categoria")
public record CategoriaCadastroRequest(

    @Schema (description = "Nome da categoria", example = "Falta de Iluminação")
    @NotNull(message = "O nome da descrição não pode ser nulo")
    String nome,
    
    @Schema (description = "Descrição da categoria, deve ter o mínimo de 3 caracteres", minLength = 3, example = "Esta categoria servirá para as ocorrências de falta de iluminação.")
    @Size(message = "O tamanho da descrição deve ser de no mínimo 3 caracteres", min=3)
    String descricao
) {

}
