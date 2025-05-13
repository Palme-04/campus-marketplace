package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * REST Controller for handling image retrieval.
 * Provides an endpoint for serving user images stored on the server.
 */
@RestController
public class ImageController {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    static final String BASE_PATH = "/images";

    /**
     * Retrieves an image file by its filename.
     *
     * @param filename The name of the image file to retrieve.
     * @return A {@link ResponseEntity} containing the image resource if found,
     *         or an appropriate HTTP error response if the image is not found or inaccessible.
     */
    @GetMapping("/images/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable("filename") String filename) {
        LOG.info("GET " + BASE_PATH + "/{}", filename);
        try {
            Path imagePath = Paths.get("../uploads/users/" + filename);
            Resource image = new UrlResource(imagePath.toUri());

            if (image.exists()) {
                return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(Files.probeContentType(imagePath)))
                    .body(image);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

}

