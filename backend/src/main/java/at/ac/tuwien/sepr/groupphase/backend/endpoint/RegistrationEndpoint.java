package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StripeService;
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
    private final StripeService stripeService;

    public RegistrationEndpoint(UserService userService, StripeService stripeService) {
        this.userService = userService;
        this.stripeService = stripeService;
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
            "ACTIVE"
            );

        ApplicationUserDetailDto dto = userService.register(appUserCreateDto);
        stripeService.createStripeCustomer(dto.id(), dto.getEmail());
        return dto;
    }

}


