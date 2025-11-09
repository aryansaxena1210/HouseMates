package com.example.backend.model.attachment;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Entity
public class Attachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(length = 16777215) // MEDIUMBLOB for MySQL (16MB max)
    private byte[] data;

    private String contentType; // e.g., "image/jpeg", "application/pdf"

    private String fileName; // Original filename

    private Long fileSize; // Size in bytes

    private LocalDateTime uploadedAt = LocalDateTime.now();

    // Helper methods
    public boolean isImage() {
        return contentType != null && contentType.startsWith("image/");
    }

    public boolean isPdf() {
        return "application/pdf".equals(contentType);
    }

    public boolean isVideo() {
        return contentType != null && contentType.startsWith("video/");
    }

    public String getFileExtension() {
        if (fileName != null && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        }
        return null;
    }
}

//private void validateExtension(String extension, String contentType) {
//    Map<String, List<String>> validExtensions = new HashMap<>();
//    validExtensions.put("pdf", List.of("application/pdf"));
//    validExtensions.put("jpg", List.of("image/jpeg"));
//    validExtensions.put("jpeg", List.of("image/jpeg"));
//    validExtensions.put("png", List.of("image/png"));
//    validExtensions.put("gif", List.of("image/gif"));
//    validExtensions.put("webp", List.of("image/webp"));
//    validExtensions.put("doc", List.of("application/msword"));
//    validExtensions.put("docx", List.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
//    validExtensions.put("xls", List.of("application/vnd.ms-excel"));
//    validExtensions.put("xlsx", List.of("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
//    validExtensions.put("txt", List.of("text/plain"));
//    validExtensions.put("zip", List.of("application/zip", "application/x-zip-compressed"));
//    validExtensions.put("mp4", List.of("video/mp4"));
//    validExtensions.put("mov", List.of("video/quicktime"));
//
//    List<String> allowedContentTypes = validExtensions.get(extension);
//    if (allowedContentTypes == null || !allowedContentTypes.contains(contentType)) {
//        throw new RuntimeException("File extension does not match content type");
//    }