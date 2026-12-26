package it.workflowmanager.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProfilePhotoService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private final Path uploadDirectory;

    public ProfilePhotoService(
            @Value("${app.upload.dir}") String uploadDirectory) {

        this.uploadDirectory = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();
    }

    public String storeProfilePhoto(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Selezionare un'immagine.");
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException(
                    "Formato non valido. Sono ammessi JPG, PNG e WEBP.");
        }

        try {
            Files.createDirectories(uploadDirectory);

            String originalFilename = file.getOriginalFilename();

            String extension = getExtension(originalFilename);

            String filename = UUID.randomUUID() + extension;

            Path destination = uploadDirectory.resolve(filename).normalize();

            if (!destination.startsWith(uploadDirectory)) {
                throw new IllegalArgumentException("Nome file non valido.");
            }

            Files.copy(file.getInputStream(), destination);

            return "/uploads/profile-photos/" + filename;

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Errore durante il salvataggio dell'immagine.", exception);
        }
    }

    private String getExtension(String filename) {

        if (filename == null || !filename.contains(".")) {
            throw new IllegalArgumentException(
                    "Il file deve avere un'estensione valida.");
        }

        String extension = filename.substring(filename.lastIndexOf("."))
                .toLowerCase();

        if (!Set.of(".jpg", ".jpeg", ".png", ".webp").contains(extension)) {
            throw new IllegalArgumentException(
                    "Estensione non valida.");
        }

        return extension;
    }
}