package com.tg.avisaai.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.awspring.cloud.s3.S3Template;
import software.amazon.awssdk.services.s3.S3Client;

import io.awspring.cloud.s3.InMemoryBufferingS3OutputStreamProvider;
import io.awspring.cloud.s3.Jackson2JsonS3ObjectConverter;
import io.awspring.cloud.s3.S3ObjectConverter;
import io.awspring.cloud.s3.S3OutputStreamProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
public class S3Config {

    @Value ("${spring.cloud.aws.credentials.access-key}")
    private String accessKey;

    @Value("${spring.cloud.aws.credentials.secret-key}")
    private String secretKey;


    @Bean
    public S3Template s3Template(
            S3Client s3Client, 
            S3OutputStreamProvider s3OutputStreamProvider, 
            S3ObjectConverter s3ObjectConverter, 
            S3Presigner s3Presigner) {
        
        return new S3Template(s3Client, s3OutputStreamProvider, s3ObjectConverter, s3Presigner);
    }

    @Bean
    public S3Client s3Client() {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
        return S3Client.builder()
                .region(Region.SA_EAST_1) 
                 .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();
    }




    @Bean
    public S3OutputStreamProvider s3OutputStreamProvider(S3Client s3Client) {
        return new InMemoryBufferingS3OutputStreamProvider(s3Client, null, null);
    }

    @Bean 
    public S3ObjectConverter s3ObjectConverter() {
        ObjectMapper localMapper = new ObjectMapper();
        localMapper.registerModule(new JavaTimeModule());
        
        return new Jackson2JsonS3ObjectConverter(localMapper);
    }

    @Bean
    public S3Presigner s3Presigner() {
         AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
        return S3Presigner.builder()
                .region(Region.SA_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();
    }
}