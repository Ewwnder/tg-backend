package com.tg.avisaai.model.Ocorrência;

import org.springframework.web.multipart.MultipartFile;

public interface FotoStorageRepository {

    String salvarArquivo(MultipartFile arqFile);
    
} 