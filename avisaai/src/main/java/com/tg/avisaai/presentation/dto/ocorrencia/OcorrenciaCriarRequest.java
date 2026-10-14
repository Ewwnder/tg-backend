package com.tg.avisaai.presentation.dto.ocorrencia;

import jakarta.validation.constraints.NotNull;

public record OcorrenciaCriarRequest(
    
    @NotNull(message = "O id da categoria não pode ser nulo")
    String categoriaId,

    @NotNull(message = "O nome da categoria não pode ser nulo")
    String categoriaNome,

    @NotNull(message = "A descrição da ocorrência não pode ser nulo")
    String descricao,

    @NotNull(message = "A latitude não pode ser nula")
    double latitude,

    @NotNull(message = "A longitude não pode ser nula")
    double longitude,

    @NotNull(message = "O logradouro não pode ser nula")
    String logradouro,

    @NotNull(message = "O bairro não pode ser nulo")
    String bairro,

    @NotNull(message = "A cidade não pode ser nula")
    String cidade,

    @NotNull(message = "O estado não pode ser nulo")
    String estado

) {

}
