package com.tg.avisaai.model.Ocorrencia;

import org.springframework.web.multipart.MultipartFile;

public interface FotoStorageRepository {

    String salvarArquivo(MultipartFile arqFile);
    
} 