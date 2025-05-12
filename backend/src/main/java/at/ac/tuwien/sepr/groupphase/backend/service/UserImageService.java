package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

/**
 * Service interface for handling user images.
 * Provides functionality to save and delete images associated with user entities.
 */
public interface UserImageService {
    /**
     * Saves an uploaded user image and returns the generated filename.
     *
     * @param image The {@link MultipartFile} representing the uploaded image.
     * @return The unique filename under which the image is stored, or {@code null} if the file is empty.
     * @throws IOException If an error occurs while saving the image.
     */
    String saveImage(MultipartFile image) throws IOException;

    /**
     * Deletes a user image file from storage.
     *
     * @param filename The name of the image file to delete.
     *                If the file does not exist, no action is taken.
     */
    void deleteImage(String filename) throws IOException;

    /**
     * Deletes the image associated with the user identified by the given ID.
     * This includes both the file from storage and the path reference in the database.
     *
     * @param userId The ID of the user whose image should be deleted.
     * @throws NotFoundException If the user does not exist.
     * @throws IOException If an error occurs while deleting the image.
     */
    void deleteImageForUser(int userId) throws NotFoundException, IOException;
}
