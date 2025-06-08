package at.ac.tuwien.sepr.groupphase.backend.integrationtest.repository;

import at.ac.tuwien.sepr.groupphase.backend.repository.impl.UserImageFileRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class UserImageFileRepositoryTest {

    private static final String TEST_UPLOAD_DIR = "build/test-user-images";
    private UserImageFileRepository repo;

    @BeforeEach
    void setup() {
        repo = new UserImageFileRepository();

        try {
            var field = UserImageFileRepository.class.getDeclaredField("uploadDir");
            field.setAccessible(true);
            field.set(repo, TEST_UPLOAD_DIR);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject uploadDir", e);
        }
    }

    @AfterEach
    void cleanup() throws IOException {
        Path dir = Path.of(TEST_UPLOAD_DIR);
        if (Files.exists(dir)) {
            Files.walk(dir)
                .map(Path::toFile)
                .sorted((a, b) -> -a.compareTo(b))
                .forEach(file -> {
                    if (!file.delete()) file.deleteOnExit();
                });
        }
    }

    @Test
    void save_shouldStoreFileAndReturnFilename_usingRealTestImage() throws IOException {
        try (var inputStream = getClass().getClassLoader().getResourceAsStream("test-images/test-image.jpg")) {
            assertThat(inputStream).isNotNull();

            MockMultipartFile mockFile = new MockMultipartFile(
                "file", "test-image.jpg", "image/jpeg", inputStream
            );

            String filename = repo.save(mockFile);

            assertThat(filename).isNotNull();
            assertThat(filename).contains("test-image.jpg");

            Path savedFile = Path.of(TEST_UPLOAD_DIR, filename);
            assertThat(Files.exists(savedFile)).isTrue();
        }
    }

    @Test
    void save_shouldReturnNull_whenFileIsEmpty() throws IOException {
        MockMultipartFile emptyFile = new MockMultipartFile("file", "empty.txt", "text/plain", new byte[0]);

        String result = repo.save(emptyFile);
        assertThat(result).isNull();
    }

    @Test
    void save_shouldReturnNull_whenFileIsNull() throws IOException {
        String result = repo.save(null);
        assertThat(result).isNull();
    }

    @Test
    void delete_shouldRemoveExistingFile() throws IOException {
        String content = "to-delete";
        String name = UUID.randomUUID() + "-delete.txt";
        Path path = Path.of(TEST_UPLOAD_DIR, name);
        Files.createDirectories(path.getParent());
        Files.write(path, content.getBytes());

        repo.delete(name);

        assertThat(Files.exists(path)).isFalse();
    }

    @Test
    void delete_shouldDoNothing_whenFileDoesNotExist() {
        assertThatCode(() -> repo.delete("nonexistent.txt")).doesNotThrowAnyException();
    }

    @Test
    void delete_shouldDoNothing_whenFilenameIsNullOrBlank() {
        assertThatCode(() -> repo.delete(null)).doesNotThrowAnyException();
        assertThatCode(() -> repo.delete("")).doesNotThrowAnyException();
        assertThatCode(() -> repo.delete("   ")).doesNotThrowAnyException();
    }

    @Test
    void delete_shouldThrowRuntimeException_whenIOExceptionOccurs() throws Exception {
        String filename = "lockedfile.txt";
        Path path = Path.of(TEST_UPLOAD_DIR, filename);
        Files.createDirectories(path.getParent());
        Files.writeString(path, "content");


        path.toFile().setWritable(false);

        assertThatThrownBy(() -> repo.delete(filename))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Could not delete user image");


        path.toFile().setWritable(true);
    }
}
