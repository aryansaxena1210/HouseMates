package com.example.backend.test_service;

import com.example.backend.model.attachment.Attachment;
import com.example.backend.repository.AttachmentRepository;
import com.example.backend.service.AttachmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AttachmentServiceTest {

    @Mock
    private AttachmentRepository attachmentRepository;

    @InjectMocks
    private AttachmentService attachmentService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------------- saveFile SUCCESS ----------------

    @Test
    void saveFile_success() throws Exception {
        MultipartFile file = mock(MultipartFile.class);

        when(file.getOriginalFilename()).thenReturn("test.pdf");
        when(file.getContentType()).thenReturn("application/pdf");
        when(file.getBytes()).thenReturn("hello".getBytes());

        Attachment saved = new Attachment();
        saved.setId(1L);
        saved.setFileName("test.pdf");
        saved.setFileType("application/pdf");
        saved.setData("hello".getBytes());

        when(attachmentRepository.save(any(Attachment.class))).thenReturn(saved);

        Attachment result = attachmentService.saveFile(file);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("test.pdf", result.getFileName());
        assertEquals("application/pdf", result.getFileType());
        assertArrayEquals("hello".getBytes(), result.getData());

        verify(attachmentRepository).save(any(Attachment.class));
    }

    // ---------------- saveFile IOException → RuntimeException ----------------

    @Test
    void saveFile_IOException_throwsRuntimeException() throws Exception {
        MultipartFile file = mock(MultipartFile.class);

        when(file.getOriginalFilename()).thenReturn("bad.txt");
        when(file.getContentType()).thenReturn("text/plain");
        when(file.getBytes()).thenThrow(new IOException("read failed"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> attachmentService.saveFile(file));

        assertTrue(ex.getMessage().contains("Failed to store file"));
        assertTrue(ex.getCause() instanceof IOException);

        verify(attachmentRepository, never()).save(any());
    }

    // ---------------- getFile SUCCESS ----------------

    @Test
    void getFile_success() {
        Attachment attachment = new Attachment();
        attachment.setId(5L);

        when(attachmentRepository.findById(5L)).thenReturn(Optional.of(attachment));

        Attachment result = attachmentService.getFile(5L);

        assertNotNull(result);
        assertEquals(5L, result.getId());
        verify(attachmentRepository).findById(5L);
    }

    // ---------------- getFile NOT FOUND ----------------

    @Test
    void getFile_notFound_throwsException() {
        when(attachmentRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> attachmentService.getFile(99L));

        assertEquals("File not found", ex.getMessage());

        verify(attachmentRepository).findById(99L);
    }
}
