package com.tg.avisaai.application.shared;

import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Uri;

@Service
public class ExcluirFotoS3Service {

    private static final Logger log =
        LoggerFactory.getLogger(
            ExcluirFotoS3Service.class
        );

    private final S3Client s3Client;

    @Value("${avisaai.exclusao.bucket}")
    private String bucket;

    public ExcluirFotoS3Service(
        S3Client s3Client
    ) {

        this.s3Client = s3Client;
    }

    public void excluir(String urlFoto) {

        // OCORRÊNCIA SEM FOTO

        if (urlFoto == null || urlFoto.isBlank()) {
            return;
        }

        // IDENTIFICAR BUCKET E CHAVE DO ARQUIVO

        S3Uri s3Uri = s3Client.utilities()
            .parseUri(URI.create(urlFoto));

        String bucketFoto = s3Uri.bucket()
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Bucket da foto não identificado."
                )
            );

        String key = s3Uri.key()
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Chave da foto não identificada."
                )
            );

        // VALIDAR SE A FOTO PERTENCE AO BUCKET

        if (!bucket.equals(bucketFoto)) {

            throw new IllegalArgumentException(
                "A foto não pertence ao bucket da aplicação."
            );
        }

        if (key.isBlank()) {

            throw new IllegalArgumentException(
                "Chave da foto inválida."
            );
        }

        // EXCLUIR ARQUIVO DO S3

        s3Client.deleteObject(request -> request
            .bucket(bucket)
            .key(key)
        );

        log.info(
            "Foto excluída do S3: {}",
            key
        );
    }
}