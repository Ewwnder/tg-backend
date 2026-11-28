
package com.tg.avisaai.presentation.dto.ocorrencia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OcorrenciaCriarRequest(

    @NotBlank(message = "O id da categoria não pode ser vazio")
    String categoriaId,

    @NotBlank(message = "A descrição não pode ser vazia")
    @Size(min = 10, message = "A descrição deve possuir no mínimo 10 caracteres")
    String descricao,

    @NotNull(message = "A latitude não pode ser nula")
    Double latitude,

    @NotNull(message = "A longitude não pode ser nula")
    Double longitude,

    @NotBlank(message = "O logradouro não pode ser vazio")
    String logradouro,

    @NotBlank(message = "O bairro não pode ser vazio")
    String bairro,

    @NotBlank(message = "A cidade não pode ser vazia")
    String cidade,

    @NotBlank(message = "O estado não pode ser vazio")
    String estado

) {}
