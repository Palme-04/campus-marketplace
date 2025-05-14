package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.repository.UserImageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Implementation of the {@link UserImageRepository} interface that handles
 * file system storage and deletion of user images.
 *
 * <p>
 * Images are stored in a configurable upload directory.
 */
@Repository
public class UserImageFileRepository implements UserImageRepository {
    @Value("${article.images.path}")
    private String uploadDir;

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /**
     * {@inheritDoc}
     */
    @Override
    public String save(MultipartFile file) throws IOException {
        LOG.trace("save(file={})", file != null ? file.getOriginalFilename() : "null");
        if (file == null || file.isEmpty()) {
            return null;
        }

        // Generate a unique filename
        String filename = UUID.randomUUID() + "-" + file.getOriginalFilename();
        Path filepath = Path.of(uploadDir, filename);

        LOG.debug(filepath.toString());

        // Ensure the directory exists
        Files.createDirectories(filepath.getParent());

        // Save the file
        Files.copy(file.getInputStream(), filepath, StandardCopyOption.REPLACE_EXISTING);

        return filename;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(String filename) throws IOException {
        LOG.trace("delete(filename={})", filename);
        if (filename == null || filename.isBlank()) {
            LOG.warn("Attempted to delete an image with an invalid filename: {}", filename);
            return;
        }

        Path filepath = Path.of(uploadDir, filename);

        try {
            if (Files.exists(filepath)) {
                Files.delete(filepath);
                LOG.info("Successfully deleted user image: {}", filename);
            } else {
                LOG.warn("User image not found, could not delete: {}", filename);
            }
        } catch (IOException e) {
            LOG.error("Error deleting user image: {}", filename, e);
            throw new RuntimeException("Could not delete user image: " + filename, e);
        }
    }
}