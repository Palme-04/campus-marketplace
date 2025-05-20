package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminUserEndpoint.class);
    private final UserService userService;

    public AdminUserEndpoint(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<ApplicationUserDetailDto>> getAllUsers() {
        LOGGER.info("Admin requested list of all users");
        List<ApplicationUserDetailDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}
