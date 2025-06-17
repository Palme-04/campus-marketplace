package at.ac.tuwien.sepr.groupphase.backend.integrationtest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserImageRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.ImageValidator;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.UserImageServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserImageServiceImplTest {

    @Mock
    private AccountJdbcDao dao;

    @Mock
    private UserImageRepository imageRepo;

    @Mock
    private ImageValidator imageValidator;

    private UserImageServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserImageServiceImpl(dao, imageRepo, imageValidator);
    }

    @Test
    void saveImage_withValidImage_shouldReturnFilename() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.getOriginalFilename()).thenReturn("test.jpg");
        when(imageValidator.validate(mockFile)).thenReturn(List.of());
        when(imageRepo.save(mockFile)).thenReturn("saved/test.jpg");

        String result = service.saveImage(mockFile);

        assertEquals("saved/test.jpg", result);
        verify(imageRepo).save(mockFile);
    }

    @Test
    void saveImage_withInvalidImage_shouldThrowValidationException() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.getOriginalFilename()).thenReturn("bad.png");
        when(imageValidator.validate(mockFile)).thenReturn(List.of("Invalid format"));

        assertThrows(ValidationException.class, () -> service.saveImage(mockFile));
        verify(imageRepo, never()).save(any());
    }


    @Test
    void deleteImage_shouldCallImageRepoDelete() throws Exception {
        service.deleteImage("test.jpg");
        verify(imageRepo).delete("test.jpg");
    }

    @Test
    void deleteImageForUser_withImage_shouldDeleteAndRemovePath() throws Exception {
        int userId = 42;
        ApplicationUserDetailDto user = new ApplicationUserDetailDto(
            userId, "user", "email@example.com", "ROLE_USER", UserStatus.ACTIVE,
            "test.jpg", null, null, null, null, null
        );

        when(dao.getById(userId)).thenReturn(user);

        service.deleteImageForUser(userId);

        verify(imageRepo).delete("test.jpg");
        verify(dao).removeImagePath(userId);
    }

    @Test
    void deleteImageForUser_withoutImage_shouldDoNothing() throws Exception {
        int userId = 1;
        ApplicationUserDetailDto user = new ApplicationUserDetailDto(
            userId, "user", "email@example.com", "ROLE_USER", UserStatus.ACTIVE,
            null, null, null, null, null, null
        );

        when(dao.getById(userId)).thenReturn(user);

        service.deleteImageForUser(userId);

        verify(imageRepo, never()).delete(any());
        verify(dao, never()).removeImagePath(anyInt());
    }
}
