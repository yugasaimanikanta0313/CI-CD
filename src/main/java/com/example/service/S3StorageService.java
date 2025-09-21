package com.example.service;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@ConditionalOnExpression("'${upload.directory}'.startsWith('s3://')")
public class S3StorageService implements StorageService {

    private final S3Client s3Client;
    private final String bucketName;
    private final String basePath;
    private final String region; // ✅ Added

    public S3StorageService(
            @Value("${upload.directory}") String uploadDir,
            @Value("${cloud.aws.credentials.accessKey}") String accessKey,
            @Value("${cloud.aws.credentials.secretKey}") String secretKey,
            @Value("${cloud.aws.region.static}") String regionStr) {

        this.region = regionStr; // ✅ Now works!

        URI uri = URI.create(uploadDir);
        this.bucketName = uri.getHost();
        this.basePath = uri.getPath().replaceFirst("^/", "");

        AwsBasicCredentials awsCreds = AwsBasicCredentials.create(accessKey, secretKey);
        this.s3Client = S3Client.builder()
                .region(Region.of(regionStr))
                .credentialsProvider(StaticCredentialsProvider.create(awsCreds))
                .build();
    }

    @Override
    public String saveFile(MultipartFile file, String subdirectory) throws IOException {
        if (file == null || file.isEmpty()) return null;

        String filename = UUID.randomUUID() + "-" + file.getOriginalFilename();
        String key = basePath + "/" + subdirectory + "/" + filename;

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .contentType(file.getContentType())
                        .build(),
                RequestBody.fromBytes(file.getBytes())
        );

        // ✅ Return full S3 public URL
        return "https://" + bucketName + ".s3." + region + ".amazonaws.com/" + key;
    }

    @Override
    public byte[] loadFile(String relativePath) throws IOException {
        String key = basePath + "/" + relativePath;

        ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObject(
                GetObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build(),
                ResponseTransformer.toBytes()
        );

        return objectBytes.asByteArray();
    }
}



//@Override
//public String saveFile(MultipartFile file, String subdirectory) throws IOException {
//  if (file == null || file.isEmpty()) return null;
//
//  String filename = UUID.randomUUID() + "-" + file.getOriginalFilename();
//  String key = basePath + "/" + subdirectory + "/" + filename;
//
//  s3Client.putObject(
//          PutObjectRequest.builder()
//                  .bucket(bucketName)
//                  .key(key)
//                  .contentType(file.getContentType())
//                  .build(),
//          RequestBody.fromBytes(file.getBytes())
//  );
//
//  return subdirectory + "/" + filename;
//}
