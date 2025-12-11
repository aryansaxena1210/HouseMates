package com.example.backend.test_controller;

import com.example.backend.controller.AttachmentController;
import com.example.backend.model.attachment.Attachment;
import com.example.backend.service.AttachmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AttachmentControllerTest {

    @Mock
    private AttachmentService attachmentService;

    @InjectMocks
    private AttachmentController attachmentController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------- uploadFile ----------

    @Test
    void uploadFile_success_returnsAttachment() {
        MultipartFile file = mock(MultipartFile.class);

        Attachment attachment = new Attachment();
        attachment.setId(1L);
        attachment.setFileName("test.txt");
        attachment.setFileType("text/plain");

        when(attachmentService.saveFile(file)).thenReturn(attachment);

        ResponseEntity<Attachment> response = attachmentController.uploadFile(file);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("test.txt", response.getBody().getFileName());
        assertEquals("text/plain", response.getBody().getFileType());

        verify(attachmentService).saveFile(file);
    }

    // ---------- downloadFile ----------

    @Test
    void downloadFile_success_returnsBytesAndHeaders() {
        Long id = 5L;
        byte[] data = "hello world".getBytes();

        Attachment attachment = new Attachment();
        attachment.setId(id);
        attachment.setFileName("doc.pdf");
        attachment.setFileType("application/pdf");
        attachment.setData(data);

        when(attachmentService.getFile(id)).thenReturn(attachment);

        ResponseEntity<byte[]> response = attachmentController.downloadFile(id);

        assertEquals(200, response.getStatusCodeValue());
        assertArrayEquals(data, response.getBody());

        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());

        String contentDisposition = response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION);
        assertNotNull(contentDisposition);
        assertTrue(contentDisposition.contains("attachment;"));
        assertTrue(contentDisposition.contains("filename=\"doc.pdf\""));

        verify(attachmentService).getFile(id);
    }
}
