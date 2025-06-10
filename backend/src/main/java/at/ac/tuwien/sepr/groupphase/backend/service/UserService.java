package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface UserService extends UserDetailsService {

    /**
     * Find a user in the context of Spring Security based on the email address.
     * <br>
     * For more information have a look at this tutorial:
     * https://www.baeldung.com/spring-security-authentication-with-a-database
     *
     * @param email the email address
     * @return a Spring Security user
     * @throws UsernameNotFoundException is thrown if the specified user does not exists
     */
    @Override
    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;

    /**
     * Find an application user based on the email address.
     *
     * @param email the email address
     * @return a application user
     */
    ApplicationUser findApplicationUserByEmail(String email);


    /**
     * Find an application user based on the id.
     *
     * @param id the id of the user
     * @return a application user
     */
    ApplicationUserDetailDto findApplicationUserById(int id);


    /**
     * Updates an existing application user with the specified ID using the provided user data and optional profile image.
     *
     * @param id        the ID of the application user to update
     * @param userData  the data to update the user with, such as name, email, or other relevant fields
     * @param image     an optional profile image file to associate with the user
     * @param deleteImage    set to true if image should be deleted
     * @return          the updated {@link ApplicationUser} containing the user's new details
     * @throws ValidationException if the provided data is invalid
     * @throws IOException if an error occurs during file processing
     */
    ApplicationUser updateApplicationUserById(int id, ApplicationUserUpdateDto userData, MultipartFile image, boolean deleteImage) throws ValidationException, IOException;

    /**
     * Log in a user.
     *
     * @param userLoginDto login credentials
     * @return the JWT, if successful
     * @throws org.springframework.security.authentication.BadCredentialsException if credentials are bad
     */
    String login(UserLoginDto userLoginDto);

    /**
     * Register a new user.
     *
     * @param userCreateDto registration credentials
     * @return the created ApplicationUserDetails of the account, if successful
     * @throws at.ac.tuwien.sepr.groupphase.backend.exception.UserAlreadyTakenException if user already exists
     */
    ApplicationUserDetailDto register(ApplicationUserCreateDto userCreateDto);

    List<ApplicationUserDetailDto> getAllUsers();

    /**
     * Delete a user by their ID.
     *
     * @param id the ID of the user to delete
     * @throws at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException if no user with the given ID exists
     */
    Boolean deleteApplicationUserById(int id, String password);

    void changeUserStatus(int userId, UserStatus status);

    void adminDeleteUserbyId(int id);


}
