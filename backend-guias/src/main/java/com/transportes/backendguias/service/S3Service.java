package com.transportes.backendguias.service;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.auth.BasicSessionCredentials; 
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.IOException;

@Service
public class S3Service {

    @Value("${aws.s3.access-key}")
    private String accessKey;
    
    @Value("${aws.s3.secret-key}")
    private String secretKey;

    @Value("${aws.s3.session-token:}")  
    private String sessionToken;
    
    @Value("${aws.s3.region}")
    private String region;
    
    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    private AmazonS3 s3Client;

    @PostConstruct
    private void initialize() {
        AWSCredentials credentials;
        
        // Si hay session token, usar credenciales temporales
        if (sessionToken != null && !sessionToken.isEmpty()) {
            credentials = new BasicSessionCredentials(accessKey, secretKey, sessionToken);
        } else {
            credentials = new BasicAWSCredentials(accessKey, secretKey);
        }
        
        this.s3Client = AmazonS3ClientBuilder
                .standard()
                .withCredentials(new AWSStaticCredentialsProvider(credentials))
                .withRegion(region)
                .build();
    }

    public String uploadGuiaPdf(byte[] pdfBytes, String guiaId) {
        String fileName = "guias/guia_" + guiaId + ".pdf";
        
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType("application/pdf");
        metadata.setContentLength(pdfBytes.length);
        
        ByteArrayInputStream inputStream = new ByteArrayInputStream(pdfBytes);
        PutObjectRequest request = new PutObjectRequest(bucketName, fileName, inputStream, metadata);
        s3Client.putObject(request);
        
        return s3Client.getUrl(bucketName, fileName).toString();
    }

    public byte[] downloadGuiaPdf(String fileName) {
        try {
            S3Object s3Object = s3Client.getObject(bucketName, fileName);
            return IOUtils.toByteArray(s3Object.getObjectContent());
        } catch (IOException e) {
            throw new RuntimeException("Error al descargar el PDF de S3", e);
        }
    }

    public void deleteFile(String fileName) {
        s3Client.deleteObject(bucketName, fileName);
    }
}