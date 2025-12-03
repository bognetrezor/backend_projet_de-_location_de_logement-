package cm.monlogement.backend.util;

import cm.monlogement.backend.entity.TypeMedia;
import cm.monlogement.backend.exception.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Utilitaire pour la gestion des uploads de fichiers
 */
@Component
public class FileUploadUtil {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadUtil.class);

    @Value("${app.upload.dir:uploads/}")
    private String uploadDir;

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
        "image/jpeg", "image/jpg", "image/png", "image/webp", "image/gif"
    );

    private static final List<String> ALLOWED_VIDEO_TYPES = Arrays.asList(
        "video/mp4", "video/avi", "video/mov"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    /**
     * Uploader un fichier
     */
    public String uploadFile(MultipartFile file, String subDirectory) throws IOException {
        // Validation du fichier
        validateFile(file);

        // Créer le répertoire de destination
        Path uploadPath = createUploadDirectory(subDirectory);

        // Générer un nom de fichier unique
        String fileName = generateUniqueFileName(file.getOriginalFilename());

        // Chemin complet du fichier
        Path filePath = uploadPath.resolve(fileName);

        // Copier le fichier
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        logger.info("Fichier uploadé avec succès: {}", filePath.toString());

        // Retourner l'URL relative
        return "/" + uploadDir + subDirectory + "/" + fileName;
    }

    /**
     * Uploader plusieurs fichiers
     */
    public List<String> uploadMultipleFiles(List<MultipartFile> files, String subDirectory) throws IOException {
        return files.stream()
                .map(file -> {
                    try {
                        return uploadFile(file, subDirectory);
                    } catch (IOException e) {
                        logger.error("Erreur lors de l'upload du fichier: {}", file.getOriginalFilename(), e);
                        throw new BadRequestException("Erreur lors de l'upload du fichier: " + file.getOriginalFilename());
                    }
                })
                .toList();
    }

    /**
     * Supprimer un fichier
     */
    public boolean deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            logger.error("Erreur lors de la suppression du fichier: {}", filePath, e);
            return false;
        }
    }

    /**
     * Valider un fichier
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("Le fichier est trop volumineux (max 10MB)");
        }

        String contentType = file.getContentType();
        if (contentType == null) {
            throw new BadRequestException("Type de fichier non déterminé");
        }

        if (!ALLOWED_IMAGE_TYPES.contains(contentType) && !ALLOWED_VIDEO_TYPES.contains(contentType)) {
            throw new BadRequestException("Type de fichier non autorisé: " + contentType);
        }
    }

    /**
     * Créer le répertoire d'upload
     */
    private Path createUploadDirectory(String subDirectory) throws IOException {
        Path uploadPath = Paths.get(uploadDir, subDirectory);
        
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        return uploadPath;
    }

    /**
     * Générer un nom de fichier unique
     */
    private String generateUniqueFileName(String originalFileName) {
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        
        return timestamp + "_" + uuid + extension;
    }

    /**
     * Déterminer le type de média
     */
    public TypeMedia determineMediaType(String contentType) {
        if (ALLOWED_IMAGE_TYPES.contains(contentType)) {
            return contentType.equals("image/gif") ? TypeMedia.GIF : TypeMedia.IMAGE;
        } else if (ALLOWED_VIDEO_TYPES.contains(contentType)) {
            return TypeMedia.VIDEO;
        }
        return null;
    }

    /**
     * Vérifier si un fichier est une image
     */
    public boolean isImageFile(String contentType) {
        return ALLOWED_IMAGE_TYPES.contains(contentType);
    }

    /**
     * Vérifier si un fichier est une vidéo
     */
    public boolean isVideoFile(String contentType) {
        return ALLOWED_VIDEO_TYPES.contains(contentType);
    }
}
