package com.tg.avisaai.model.Ocorrencia;

import org.apache.tomcat.util.http.fileupload.FileUpload;
import org.springframework.web.multipart.MultipartFile;

public interface FotoStorageRepository {

    String salvarArquivo(MultipartFile arqFile);
    String salvarArquivo(FileUpload fileUpload);
} 