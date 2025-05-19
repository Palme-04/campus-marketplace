package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.service.ArticleImageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ArticleImageServiceImpl implements ArticleImageService {

    @Value("${article.images.path}")
    private String uploadPath;

    private final ImageValidator imageValidator;

    public ArticleImageServiceImpl(ImageValidator imageValidator) {
        this.imageValidator = imageValidator;
    }

    @Override
    public List<String> saveImages(int articleId, List<MultipartFile> images) throws IOException {
        if (images == null || images.isEmpty()) {
            return List.of();
        }

        List<String> allValidationErrors = new ArrayList<>();

        for (MultipartFile image : images) {
            List<String> validationErrors = imageValidator.validate(image);
            allValidationErrors.addAll(validationErrors);
        }

        if (!allValidationErrors.isEmpty()) {
            throw new IllegalArgumentException(String.join("\n", allValidationErrors));
        }

        Path dirPath = Paths.get(uploadPath);
        Files.createDirectories(dirPath);

        List<String> filenames = new ArrayList<>();

        for (MultipartFile image : images) {
            String filename = UUID.randomUUID() + "-" + image.getOriginalFilename();
            Path destination = dirPath.resolve(filename);
            Files.copy(image.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            filenames.add(filename);
        }

        return filenames;
    }

    @Override
    public void deleteImage(String filename) throws IOException {
        if (filename == null || filename.isBlank()) {
            return;
        }
        Path filePath = Paths.get(uploadPath).resolve(filename);
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new IOException("Failed to delete image: " + filename, e);
        }
    }
}

