package com.tg.avisaai.presentation.dto.localizacao;

public record LocalizacaoResponse(
    String longitude,
    String latitude,
    String logradouro,
    String bairro,
    String cidade,
    String estado

) {

}
