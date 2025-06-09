package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PaymentRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StripeAccountCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StripeLinkResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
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
    @GetMapping("/refreshAccountOnboarding")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public void refreshAccountOnboardingLink(
        HttpServletRequest request,
        HttpServletResponse response) throws IOException {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested refresh of stripe account setup link", user.getEmail(), user.getId());

        String baseUrl = getBaseUrl(request);

        StripeLinkResponseDto dto = stripeService.generateStripeSetupLink(user.getId(), null); // TODO : get the dto form frontend
        response.sendRedirect(dto.url());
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
        @RequestBody PaymentRequestDto paymentRequest) throws ValidationException {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested a new stripe checkout session", user.getEmail(), user.getId());

        String baseUrl = getBaseUrl(request);

        Map<String, String> stripeDto = stripeService.generateStripeCheckoutSession(user.getId(), paymentRequest, baseUrl);
        return ResponseEntity.ok(stripeDto);
    }


    private String getBaseUrl(HttpServletRequest request) {
        return request.getScheme() + "://" + request.getServerName()
            + (request.getServerPort() == 80 || request.getServerPort() == 443 ? "" : ":" + request.getServerPort());
    }


}
