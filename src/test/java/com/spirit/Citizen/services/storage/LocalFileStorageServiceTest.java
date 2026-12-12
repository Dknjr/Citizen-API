package com.spirit.Citizen.services.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalFileStorageServiceTest {

    @TempDir
    Path dir;

    @Test
    void storesFileUnderRandomNameInsideDirectory() throws Exception {
        LocalFileStorageService storage = new LocalFileStorageService(dir.toString());

        String url = storage.store(new MockMultipartFile("f", "photo.PNG", "image/png", new byte[]{42}));

        assertTrue(url.startsWith("/uploads/"));
        assertTrue(url.endsWith(".png"));
        assertFalse(url.contains("photo"), "le nom d'origine ne doit pas être réutilisé");
        String fileName = url.substring("/uploads/".length());
        assertArrayEquals(new byte[]{42}, Files.readAllBytes(dir.resolve(fileName)));
    }

    @Test
    void pathTraversalInOriginalNameStaysInsideDirectory() throws Exception {
        LocalFileStorageService storage = new LocalFileStorageService(dir.toString());

        String url = storage.store(new MockMultipartFile("f", "../../../etc/evil.jpg", "image/jpeg", new byte[]{1}));

        String fileName = url.substring("/uploads/".length());
        assertTrue(Files.exists(dir.resolve(fileName)));
        try (var files = Files.list(dir.getParent())) {
            assertTrue(files.noneMatch(p -> p.getFileName().toString().equals("evil.jpg")));
        }
    }

    @Test
    void rejectsDisallowedOrMissingExtensions() throws Exception {
        LocalFileStorageService storage = new LocalFileStorageService(dir.toString());

        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new MockMultipartFile("f", "script.sh", "text/plain", new byte[]{1})));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new MockMultipartFile("f", "sans-extension", "image/jpeg", new byte[]{1})));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new MockMultipartFile("f", "vide.jpg", "image/jpeg", new byte[0])));
    }
}
