package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChangeRoleRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ChangeStatusRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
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

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateUserStatus(
        @PathVariable("id") int id,
        @RequestBody ChangeStatusRequestDto dto
    ) {
        LOGGER.info("Admin updates status of user {} to {}", id, dto.status());
        userService.changeUserStatus(id, dto.status());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApplicationUserDetailDto> getUserById(@PathVariable("id") int id) {
        ApplicationUserDetailDto dto = userService.findApplicationUserById(id);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") int id) {
        userService.adminDeleteUserbyId(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateUserRole(@PathVariable("id") int id, @RequestBody ChangeRoleRequestDto dto) {
        LOGGER.info("Admin changes role of user {} to {}", id, dto.role());
        userService.changeUserRole(id, dto.role());
        return ResponseEntity.noContent().build();
    }
}
