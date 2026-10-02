package com.tg.avisaai.application.shared;

import java.io.IOException;
import java.util.UUID;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.tg.avisaai.model.Ocorrencia.FotoStorageRepository;

import io.awspring.cloud.s3.S3Resource;
import io.awspring.cloud.s3.S3Template;

@Service
@Primary 
public class AmazonS3FileStorageService implements FotoStorageRepository {

    private final S3Template template;
    private String bucket = "avisaai-images";

    public AmazonS3FileStorageService(S3Template template){
        this.template = template;
    }

    @Override
    public String salvarArquivo(MultipartFile arqFile) {
        
        try(var file = arqFile.getInputStream()){
            String key = UUID.randomUUID().toString();
            S3Resource uploaded = template.upload(bucket, key, file);
            return key;
        } catch(IOException ex){
            throw new RuntimeException("erro ao salvar no s3:  " + ex.getMessage());
        }

    }

}
