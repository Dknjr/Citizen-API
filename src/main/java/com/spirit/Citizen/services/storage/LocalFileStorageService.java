package com.spirit.Citizen.services.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Stockage sur le disque local, utilisé quand Google Cloud n'est pas configuré
 * (développement, démonstration, tests). Les fichiers sont servis sous /uploads/.
 */
@Service
@ConditionalOnExpression("'${google.application.credentials:}'.isBlank()")
public class LocalFileStorageService implements FileStorage {

    public static final String PUBLIC_PATH = "/uploads/";

    private static final Logger log = LoggerFactory.getLogger(LocalFileStorageService.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "heic", "pdf");

    private final Path root;

    public LocalFileStorageService(@Value("${app.storage.local-dir:uploads}") String directory) throws IOException {
        this.root = Paths.get(directory).toAbsolutePath().normalize();
        Files.createDirectories(root);
        log.warn("Google Cloud n'est pas configuré : les fichiers sont enregistrés en local dans {}", root);
    }

    public Path getRoot() {
        return root;
    }

    @Override
    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide");
        }
        // Le nom d'origine n'est jamais réutilisé tel quel : on ne garde que son extension,
        // vérifiée, pour éviter qu'un nom comme "../../app.jar" sorte du dossier.
        String fileName = UUID.randomUUID() + "." + extensionOf(file.getOriginalFilename());
        Path target = root.resolve(fileName).normalize();
        if (!target.startsWith(root)) {
            throw new IllegalArgumentException("Chemin de fichier invalide");
        }
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return publicUrl(fileName);
    }

    static String extensionOf(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new IllegalArgumentException("Le fichier n'a pas d'extension");
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Type de fichier non autorisé : " + extension);
        }
        return extension;
    }

    private String publicUrl(String fileName) {
        // Dans une requête HTTP, on renvoie une URL complète (http://hote:port/uploads/...),
        // comme le faisait Google Cloud ; sinon un chemin relatif.
        if (RequestContextHolder.getRequestAttributes() != null) {
            return ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path(PUBLIC_PATH).path(fileName).toUriString();
        }
        return PUBLIC_PATH + fileName;
    }
}
