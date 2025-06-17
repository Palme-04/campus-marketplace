package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StripeAccountCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StripeLinkResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.exception.ArticleUnavailibleException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.ApplicationUserMapper;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StripeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.net.ssl.SSLEngineResult;
import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserEndpoint.class);
    private final UserService userService;
    private final StripeService stripeService;

    public PaymentEndpoint(UserService userService, StripeService stripeService) {
        this.userService = userService;
        this.stripeService = stripeService;
    }


    /**
     * Is the endpoint the stripe service redirects to if the session is expired or an error
     * occured that interupted the onboarding process.
     */
    @PostMapping("/refreshAccountOnboarding")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<StripeLinkResponseDto> refreshAccountOnboardingLink(
        HttpServletRequest request,
        HttpServletResponse response,
        @RequestBody StripeAccountCreateDto dto) throws IOException {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested refresh of stripe account setup link", user.getEmail(), user.getId());

        String baseUrl = getBaseUrl(request);

        StripeLinkResponseDto stripeDto = stripeService.generateStripeSetupLink(user.getId(), dto);
        return ResponseEntity.ok(stripeDto);
    }

    /**
     * Updates the profile information of the currently authenticated user, including an optional profile image.
     */
    @PostMapping("/createStripeAccount")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<StripeLinkResponseDto> createStripeAccountOnboardingLink(
        HttpServletRequest request,
        HttpServletResponse response,
        @RequestBody StripeAccountCreateDto dto) throws ValidationException, IOException {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested stripe account setup link", user.getEmail(), user.getId());
        LOGGER.warn("request for link!!!: return: {} , Refresh: {}", dto.returnUrl(), dto.refreshUrl());
        String baseUrl = getBaseUrl(request);

        StripeLinkResponseDto stripeDto = stripeService.generateStripeSetupLink(user.getId(), dto);
        return ResponseEntity.ok(stripeDto);
    }

    /**
     * Create a Stripe checkout session and teturn the user secret to the frontend.
     */
    @PostMapping("/createStripeCheckoutSession")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> createStripeCheckoutSession(
        HttpServletRequest request,
        HttpServletResponse response,
        @RequestBody PaymentRequestDto paymentRequest) throws ValidationException, ArticleUnavailibleException {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested a new stripe checkout session", user.getEmail(), user.getId());

        String baseUrl = getBaseUrl(request);

        Map<String, String> stripeDto = stripeService.generateStripeCheckoutSession(user.getId(), paymentRequest);
        return ResponseEntity.ok(stripeDto);
    }

    /**
     * Retrieves the status of the stripe Account onboarding phase.
     *
     * @return a {@link ResponseEntity} containing a boolean representing the completeness of the process
     */
    @GetMapping("/stripeAccountOnboardingComplete")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Boolean> isStripeAccountOnboardingOfCurrentUserComplete() {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested stripe account id", user.getEmail(), user.getId());

        Boolean finished = stripeService.stripeAccountOnboardingComplete(user.getId());
        return ResponseEntity.ok(finished);
    }

    /**
     *  Retrieves the status of the stripe Account onboarding phase of the user specified by the id.
     *
     *  @return a {@link ResponseEntity} containing a boolean representing the completeness of the process
     */
    @GetMapping("/stripeAccountOnboardingComplete/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Boolean> isStripeAccountOnboardingOfUserById(@PathVariable("userId") int userId) {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested stripe account onboarding status of user with id: {}", user.getEmail(), user.getId(), userId);

        Boolean finished = stripeService.stripeAccountOnboardingComplete(userId);
        return ResponseEntity.ok(finished);
    }


    private String getBaseUrl(HttpServletRequest request) {
        return request.getScheme() + "://" + request.getServerName()
            + (request.getServerPort() == 80 || request.getServerPort() == 443 ? "" : ":" + request.getServerPort());
    }


}
