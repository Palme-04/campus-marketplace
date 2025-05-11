package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandles;

/**
 * Mapper class responsible for converting {@link ApplicationUser} entities into various DTOs.
 */

public class ApplicationUserMapper {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


    /**
     * default constructor for ApplicationUserMapper.
     */
    public ApplicationUserMapper() {
    }

    /**
     * Converts a {@link ApplicationUser} entity into a {@link ApplicationUserDetailDto}.
     * The given maps must contain the owners and parents referenced by the horse.
     *
     * @param user the application User entity to convert
     * @return the converted {@link ApplicationUserDetailDto}
     */
    public static ApplicationUserDetailDto entityToDetailDto(
        ApplicationUser user) {
        LOGGER.trace("entityToDto({})", user);
        if (user == null) {
            return null;
        }

        return new ApplicationUserDetailDto(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole(),
            user.getStatus(),
            user.getImagePath(),
            user.getZipCode(),
            user.getCity(),
            user.getFirstname(),
            user.getLastname(),
            user.getDescription()
            );
    }
}
