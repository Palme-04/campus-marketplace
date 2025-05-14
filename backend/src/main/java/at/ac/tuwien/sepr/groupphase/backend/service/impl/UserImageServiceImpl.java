package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.service.UserImageService;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserImageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.invoke.MethodHandles;

/**
 * Implementation of the {@link UserImageService} that handles image storage and deletion for user entities.
 * Images are stored in a configurable upload directory.
 */
@Service
public class UserImageServiceImpl implements UserImageService {

    @Value("${article.images.path}")
    private String uploadDir;
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final AccountJdbcDao dao;
    private final UserImageRepository imageRepo;
    private final ImageValidator imageValidator;

    /**
     * Constructs a new instance of {@link UserImageServiceImpl}.
     *
     * @param dao       the {@link at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao} used to access and update user data in the database
     * @param imageRepo the {@link UserImageRepository} used for saving and deleting image files on disk
     */
    @Autowired
    public UserImageServiceImpl(AccountJdbcDao dao, UserImageRepository imageRepo, ImageValidator imageValidator) {
        this.dao = dao;
        this.imageRepo = imageRepo;
        this.imageValidator = imageValidator;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String saveImage(MultipartFile file) throws IOException {
        LOG.trace("saveImage(fileName={})", file.getOriginalFilename());

        var errors = imageValidator.validate(file);
        if (!errors.isEmpty()) {
            throw new ValidationException(String.join("\n", errors));
        }

        return imageRepo.save(file);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteImage(String filename) throws IOException {
        LOG.trace("deleteImage(filename={})", filename);
        imageRepo.delete(filename);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteImageForUser(int userId) throws NotFoundException, IOException {
        LOG.trace("deleteImageForUser(userId={})", userId);
        ApplicationUserDetailDto user = dao.getById(userId);

        if (user.imagePath() != null) {
            deleteImage(user.imagePath());
            dao.removeImagePath(userId);
        }
    }
}