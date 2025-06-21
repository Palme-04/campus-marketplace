package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.UserAlreadyTakenException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.ApplicationUserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.UserImageService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import com.stripe.exception.StripeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.Objects;

@Service
public class CustomUserDetailService implements UserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ApplicationUserMapper mapper = new ApplicationUserMapper();
    private final AccountJdbcDao accountJdbcDao;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenizer jwtTokenizer;
    private final ImageValidator imageValidator;
    private final UserImageService imageService;
    private final UserValidator userValidator;
    private final StripeService stripeService;

    @Autowired
    public CustomUserDetailService(AccountJdbcDao accountJdbcDao,
                                   PasswordEncoder passwordEncoder,
                                   JwtTokenizer jwtTokenizer,
                                   ImageValidator imageValidator,
                                   UserImageService imageService,
                                   UserValidator userValidator,
                                   StripeService stripeService) {
        this.accountJdbcDao = accountJdbcDao;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenizer = jwtTokenizer;
        this.imageValidator = imageValidator;
        this.imageService = imageService;
        this.userValidator = userValidator;
        this.stripeService = stripeService;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        LOGGER.debug("Load all user by email");
        try {
            ApplicationUser applicationUser = findApplicationUserByEmail(email);

            UserStatus status = applicationUser.getStatus();

            List<GrantedAuthority> grantedAuthorities;
            if (Objects.equals(applicationUser.getRole(), "ROLE_ADMIN")) {
                grantedAuthorities = AuthorityUtils.createAuthorityList("ROLE_ADMIN", "ROLE_USER");
            } else {
                grantedAuthorities = AuthorityUtils.createAuthorityList("ROLE_USER");
            }

            return new User(applicationUser.getEmail(), applicationUser.getPassword(), status == UserStatus.ACTIVE, true, true, true, grantedAuthorities);
        } catch (NotFoundException e) {
            throw new UsernameNotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public ApplicationUser findApplicationUserByEmail(String email) {
        LOGGER.debug("Find application user by email");
        ApplicationUser applicationUser = accountJdbcDao.findByEmail(email);
        if (applicationUser != null) {
            return applicationUser;
        }
        throw new NotFoundException(String.format("Could not find the user with the email address %s", email));
    }


    public ApplicationUserDetailDto findApplicationUserById(int id) {
        LOGGER.debug("Find application user by Id");
        ApplicationUserDetailDto applicationUser = accountJdbcDao.getById(id);
        if (applicationUser != null) {
            return applicationUser;
        }
        throw new NotFoundException(String.format("Could not find the user with the id %s", id));
    }

    @Override
    public ApplicationUser updateApplicationUserById(int id, ApplicationUserUpdateDto userData,
                                                     MultipartFile image,
                                                     boolean deleteImage) throws ValidationException, IOException {
        LOGGER.debug("Update application user by Id");

        ApplicationUserDetailDto accountWithThisUsername = accountJdbcDao.findByUsername(userData.username());

        if (accountWithThisUsername != null && accountWithThisUsername.getId() != id) {
            throw new ValidationException("Username is already in use ");
        }

        userValidator.validateForUpdate(userData);

        if (image != null && !image.isEmpty()) {
            var errors = imageValidator.validate(image);
            if (!errors.isEmpty()) {
                throw new ValidationException("Image validation failed " + errors);
            }
        }

        ApplicationUserDetailDto existingUser = accountJdbcDao.getByEmail(userData.email());

        if (existingUser.imagePath() != null && deleteImage) {
            imageService.deleteImage(existingUser.imagePath());
        }

        String imagePath = (image != null && !image.isEmpty()) ? imageService.saveImage(image) : null;
        String imageMediaType = (image != null && !image.isEmpty()) ? image.getContentType() : null;


        ApplicationUserUpdateDto userUpdateDto = new ApplicationUserUpdateDto(
            userData.username(), userData.email(), imagePath, imageMediaType, userData.zipCode(),
            userData.city(), userData.description(), userData.firstName(), userData.lastName()
        );

        ApplicationUser applicationUser = accountJdbcDao.updateById(id, userUpdateDto);
        if (applicationUser != null) {
            return applicationUser;
        }
        throw new NotFoundException(String.format("Could not find the user with the id %s", id));
    }

    private boolean emailAlreadyTaken(String email) {
        LOGGER.debug("check if email is already taken");
        return accountJdbcDao.findByEmail(email) != null;
    }

    private boolean usernameAlreadyTaken(String username) {
        LOGGER.debug("check if username is already taken");
        return accountJdbcDao.findByUsername(username) != null;
    }

    @Override
    public String login(UserLoginDto userLoginDto) {
        try {
            UserDetails userDetails = loadUserByUsername(userLoginDto.getEmail());

            if (userDetails != null) {
                if (!passwordEncoder.matches(userLoginDto.getPassword(), userDetails.getPassword())) {
                    throw new BadCredentialsException("Invalid username or password.");
                }

                if (!userDetails.isAccountNonExpired()
                    || !userDetails.isAccountNonLocked()
                    || !userDetails.isCredentialsNonExpired()) {
                    throw new BadCredentialsException("Invalid username or password.");
                }

                if (!userDetails.isEnabled()) {
                    throw new DisabledException("Account is disabled.");
                }

                LOGGER.warn("Here");

                ApplicationUserDetailDto userData = accountJdbcDao.getByEmail(userLoginDto.getEmail());

                List<String> roles = userDetails.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();
                return jwtTokenizer.getAuthToken(userDetails.getUsername(), roles, userData.id());
            }
        } catch (UsernameNotFoundException | NotFoundException e) {
            throw new BadCredentialsException("Invalid username or password.");
        }
        throw new BadCredentialsException("Invalid username or password.");
    }

    public ApplicationUserDetailDto register(ApplicationUserCreateDto userCreateDto) {
        if (usernameAlreadyTaken(userCreateDto.username())) {
            throw new UserAlreadyTakenException("Username already in use");
        }
        if (emailAlreadyTaken(userCreateDto.email())) {
            throw new UserAlreadyTakenException("Email already in use");
        }
        ApplicationUserCreateDto encryptUser = new ApplicationUserCreateDto(
            userCreateDto.username(),
            userCreateDto.email(),
            passwordEncoder.encode(userCreateDto.password()),
            userCreateDto.role(),
            userCreateDto.status()
        );
        int id = accountJdbcDao.create(encryptUser);
        ApplicationUser applicationUser = findApplicationUserByEmail(userCreateDto.email());
        return mapper.entityToDetailDto(applicationUser);
    }

    @Override
    public List<ApplicationUserDetailDto> getAllUsers() {
        List<ApplicationUser> users = accountJdbcDao.getAll();
        return users.stream()
            .map(ApplicationUserMapper::entityToDetailDto)
            .toList();
    }

    @Override
    public Boolean deleteApplicationUserById(int id, String password) {
        LOGGER.debug("Attempting to delete user with ID: {}", id);

        ApplicationUserDetailDto user = accountJdbcDao.getById(id);
        if (user == null) {
            throw new NotFoundException(String.format("Could not find the user with ID %s", id));
        }

        // Lade UserDetails, um an das verschlüsselte Passwort zu kommen
        UserDetails userDetails = loadUserByUsername(user.email());

        if (!passwordEncoder.matches(password, userDetails.getPassword())) {
            LOGGER.warn("Incorrect password for user ID: {}", id);
            return false;
        }

        ApplicationUser applicationUser = accountJdbcDao.findById(id);
        if ("ROLE_ADMIN".equals(applicationUser.getRole()) && applicationUser.getStatus() == UserStatus.ACTIVE) {
            int activeAdminCount = accountJdbcDao.countActiveAdmins();
            if (activeAdminCount <= 1) {
                throw new ValidationException("You cannot delete your account because you are the only active admin.");
            }
        }

        accountJdbcDao.deleteById(id);
        LOGGER.info("User with ID {} successfully deleted", id);
        return true;
    }

    @Override
    public Boolean changePassword(int id, String oldPassword, String newPassword) {
        LOGGER.debug("Attempting to change password for user ID: {}", id);

        ApplicationUserDetailDto user = accountJdbcDao.getById(id);
        if (user == null) {
            throw new NotFoundException(String.format("Could not find the user with ID %s", id));
        }

        UserDetails userDetails = loadUserByUsername(user.email());

        if (!passwordEncoder.matches(oldPassword, userDetails.getPassword())) {
            LOGGER.warn("Incorrect current password for user ID: {}", id);
            return false;
        }

        if (newPassword.length() < 8) {
            LOGGER.warn("New password too short for user ID: {} (length: {})", id, newPassword.length());
            throw new ValidationException("New password must be at least 8 characters.");
        }

        String encodedNewPassword = passwordEncoder.encode(newPassword);
        accountJdbcDao.resetPassword(id, encodedNewPassword);

        LOGGER.info("Password successfully changed for user ID {}", id);
        return true;
    }

    @Override
    public void changeUserStatus(int userId, UserStatus status) {
        ApplicationUser user = accountJdbcDao.findById(userId);

        if (user == null) {
            throw new NotFoundException("User with id " + userId + " not found");
        }

        if ("ROLE_ADMIN".equals(user.getRole()) && user.getStatus() == UserStatus.ACTIVE && status != UserStatus.ACTIVE) {
            int activeAdminCount = accountJdbcDao.countActiveAdmins();

            if (activeAdminCount <= 1) {
                throw new ValidationException("Cannot deactivate the only active admin.");
            }
        }

        accountJdbcDao.updateStatus(userId, status);
    }

    @Override
    public void adminDeleteUserbyId(int id) {
        ApplicationUser user = accountJdbcDao.findById(id);

        if (user == null) {
            throw new NotFoundException("User with id " + id + " not found");
        }

        if ("ROLE_ADMIN".equals(user.getRole()) && user.getStatus() == UserStatus.ACTIVE) {
            int activeAdminCount = accountJdbcDao.countActiveAdmins();

            if (activeAdminCount <= 1) {
                throw new ValidationException("Cannot delete the only active admin.");
            }
        }
        accountJdbcDao.deleteById(id);
    }

    @Override
    public void changeUserRole(int id, String newRole) {
        ApplicationUser user = accountJdbcDao.findById(id);

        if (user == null) {
            throw new NotFoundException("User with id " + id + " not found");
        }

        if (!"ROLE_ADMIN".equals(newRole) && !"ROLE_USER".equals(newRole)) {
            throw new ValidationException("Invalid role: " + newRole);
        }

        ApplicationUser currentUser = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (currentUser.getId() == id && "ROLE_ADMIN".equals(user.getRole()) && "ROLE_USER".equals(newRole)) {
            throw new ValidationException("You cannot remove your own admin role.");
        }

        accountJdbcDao.updateRole(id, newRole);
    }




}
