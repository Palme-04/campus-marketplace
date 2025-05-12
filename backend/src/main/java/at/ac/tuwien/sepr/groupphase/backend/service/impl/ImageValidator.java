package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

/**
 * Validates uploaded image files for allowed content types and actual image content.
 */
@Component
public class ImageValidator {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final List<String> ALLOWED_IMAGE_TYPES = new ArrayList<>();

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    @PostConstruct
    private void initAllowedTypes() {
        ALLOWED_IMAGE_TYPES.add("image/jpeg");
        ALLOWED_IMAGE_TYPES.add("image/png");
        ALLOWED_IMAGE_TYPES.add("image/gif");
    }

    /**
     * Validates the image file, checking for format and content type compliance.
     *
     * @param imageFile The image file to validate.
     * @return A list of validation error messages. Empty if the file is valid.
     */
    public List<String> validate(MultipartFile imageFile) {
        List<String> errors = new ArrayList<>();

        if (imageFile == null || imageFile.isEmpty()) {
            errors.add("Image file is required.");
            return errors;
        }

        if (imageFile.getSize() > MAX_FILE_SIZE) {
            errors.add("Image must not be larger than 5MB.");
        }

        String contentType = imageFile.getContentType();
        if (contentType == null || !isValidImageType(contentType)) {
            errors.add("Image must be in JPG, PNG, or GIF format.");
        } else if (!isValidImageContent(imageFile)) {
            errors.add("File content does not match a valid image format (JPG, PNG, or GIF).");
        }

        return errors;
    }

    private boolean isValidImageType(String contentType) {
        return ALLOWED_IMAGE_TYPES
            .stream()
            .anyMatch(type -> type.equalsIgnoreCase(contentType));
    }

    private boolean isValidImageContent(MultipartFile imageFile) {
        try {
            BufferedImage image = ImageIO.read(imageFile.getInputStream());
            return image != null;
        } catch (IOException e) {
            LOG.error("Image content validation failed: Could not read image content. Error: {}", e.getMessage(), e);
            return false;
        }
    }
}
