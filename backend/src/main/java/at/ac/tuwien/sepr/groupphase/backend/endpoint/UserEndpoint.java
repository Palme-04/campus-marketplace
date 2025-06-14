package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChangePasswordRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DeleteAccountRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StripeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.security.core.context.SecurityContextHolder;

import at.ac.tuwien.sepr.groupphase.backend.mapper.ApplicationUserMapper;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * REST controller that provides endpoints for accessing and updating user profile information.
 */

@RestController
@RequestMapping("/api/userprofile")
public class UserEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserEndpoint.class);
    private final UserService userService;
    private final StripeService stripeService;

    public UserEndpoint(UserService userService, StripeService stripeService) {
        this.userService = userService;
        this.stripeService = stripeService;
    }


    /**
     * Retrieves the profile information of the currently authenticated user.
     *
     * @return a {@link ResponseEntity} containing the detailed user profile information
     */
    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApplicationUserDetailDto> getCurrentUser() {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested profile data", user.getEmail(), user.getId());


        ApplicationUserDetailDto dto = userService.findApplicationUserById(user.getId());
        return ResponseEntity.ok(dto);
    }

    /**
     * Updates the profile information of the currently authenticated user, including an optional profile image.
     *
     * @param userData the updated user profile data
     * @param image an optional profile image to upload
     * @return a {@link ResponseEntity} containing the updated user profile information
     * @throws ValidationException if the provided data is invalid
     * @throws IOException if an error occurs during file processing
     */
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApplicationUserDetailDto> updateCurrentUser(
        @RequestPart("user") ApplicationUserUpdateDto userData,
        @RequestPart(value = "image", required = false) MultipartFile image,
        @RequestPart(value = "deleteImage", required = false) Boolean deleteImage) throws ValidationException, IOException {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested update of profile data", user.getEmail(), image);

        boolean shouldDeleteImage = Boolean.TRUE.equals(deleteImage);

        ApplicationUser entity = userService.updateApplicationUserById(user.getId(), userData, image, shouldDeleteImage);
        ApplicationUserDetailDto dto = ApplicationUserMapper.entityToDetailDto(entity);
        return ResponseEntity.ok(dto);
    }
    /**
     * Retrieves the profile information of a user by their ID.
     *
     * @param id the ID of the user to retrieve
     * @return a {@link ResponseEntity} containing the user profile information
     */

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationUserDetailDto> getUserById(@PathVariable("id") int id) {
        LOGGER.info("Requested profile data of user with id: '{}'", id);

        ApplicationUserDetailDto dto = userService.findApplicationUserById(id);

        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && dto.status() != UserStatus.ACTIVE) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(dto);
    }


    /**
     * Deletes the currently authenticated user's account.
     *
     * @return a {@link ResponseEntity} indicating success or failure
     */
    @PostMapping("/delete")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteCurrentUserAccount(@RequestBody DeleteAccountRequestDto request) {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested account deletion", user.getEmail(), user.getId());

        boolean deleted = userService.deleteApplicationUserById(user.getId(), request.getPassword());

        if (!deleted) {
            LOGGER.warn("User '{}' provided incorrect password for account deletion.", user.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid password.");
        }

        SecurityContextHolder.clearContext(); // logout effect
        return ResponseEntity.noContent().build();
    }


    /**
     * Changes the password of the currently authenticated user.
     *
     * <p>
     * The user must provide their current password and a new password with at least 8 characters.
     * If the current password is incorrect, a {@code 401 Unauthorized} response is returned.
     * If the new password does not meet validation criteria, a {@code 400 Bad Request} with a descriptive error message is returned.
     * On success, the password is updated and a {@code 204 No Content} response is returned.
     *
     * @param request the request containing the old and new passwords
     * @return a {@link ResponseEntity} indicating success or failure:
     *         <ul>
     *           <li>{@code 204 No Content} if password was successfully changed</li>
     *           <li>{@code 401 Unauthorized} if the current password is incorrect</li>
     *           <li>{@code 400 Bad Request} if the new password is invalid (e.g. too short)</li>
     *         </ul>
     * @throws ValidationException if the new password does not meet validation criteria
     */
    @PostMapping("/change-password")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequestDto request) {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("User '{}' (ID: {}) requested password change", user.getEmail(), user.getId());

        boolean success = userService.changePassword(user.getId(), request.oldPassword(), request.newPassword());

        if (!success) {
            LOGGER.warn("User '{}' provided incorrect current password.", user.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid current password.");
        }

        return ResponseEntity.noContent().build(); // 204 Success
    }







}

