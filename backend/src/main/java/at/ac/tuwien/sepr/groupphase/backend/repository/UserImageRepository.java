package at.ac.tuwien.sepr.groupphase.backend.repository;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

/**
 * A repository interface for handling user image file storage.
 *
 * <p>
 * Provides methods to save and delete image files associated with user entities.
 * Implementations are responsible for handling the underlying file operations,
 * such as storing images in a filesystem or cloud storage.
 */
public interface UserImageRepository {
    /**
     * Saves a user image to the configured upload directory.
     * A unique filename is generated for the file to avoid conflicts.
     *
     * @param file the multipart file to be saved
     * @return the generated unique filename, or {@code null} if the file was empty
     * @throws IOException if an error occurs during file saving
     */
    String save(MultipartFile file) throws IOException;

    /**
     * Deletes a user image file from the upload directory, if it exists.
     *
     * @param filename the name of the file to delete
     * @throws IOException if an I/O error occurs during deletion
     */
    void delete(String filename) throws IOException;
}
