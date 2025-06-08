package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "article.images.path=build/test-images"
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ImageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final Path sourceImagePath = Paths.get("src/test/resources/test-images/test-image.jpg");
    private final Path targetImagePath = Paths.get("build/test-images/test-image.jpg");

    @BeforeAll
    void setupTestImage() throws Exception {
        Files.createDirectories(targetImagePath.getParent());
        Files.copy(sourceImagePath, targetImagePath, StandardCopyOption.REPLACE_EXISTING);
    }

    @AfterAll
    void cleanupTestImage() throws Exception {
        Files.deleteIfExists(targetImagePath);
        Files.deleteIfExists(targetImagePath.getParent());
    }

    @Test
    void getImage_existingFile_shouldReturnOkWithImage() throws Exception {
        mockMvc.perform(get("/api/images/test-image.jpg"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.IMAGE_JPEG));
    }

    @Test
    void getImage_nonExistingFile_shouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/images/missing.jpg"))
            .andExpect(status().isNotFound());
    }

    @Test
    void getImage_invalidPath_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/images/../../etc/passwd"))
            .andExpect(status().isBadRequest());
    }
}
