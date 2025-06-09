package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/authentication/register")
public class RegistrationEndpoint {

    private final UserService userService;

    public RegistrationEndpoint(UserService userService) {
        this.userService = userService;
    }

    @PermitAll
    @PostMapping
    public ApplicationUserDetailDto registerUser(@RequestBody ApplicationUserCreateDto userCreateDto) {
        // notes: is only for user registration because everyone is permitted to send to here
        // so the role and status are set here
        ApplicationUserCreateDto appUserCreateDto = new ApplicationUserCreateDto(
            userCreateDto.username(),
            userCreateDto.email(),
            userCreateDto.password(),
            "ROLE_USER",
            UserStatus.ACTIVE
            );


        return userService.register(appUserCreateDto);
    }

}


