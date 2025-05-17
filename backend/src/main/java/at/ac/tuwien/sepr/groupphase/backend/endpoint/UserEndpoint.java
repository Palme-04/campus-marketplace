package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ApplicationUserDetailDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;

import at.ac.tuwien.sepr.groupphase.backend.mapper.ApplicationUserMapper;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/userprofile")
public class UserEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserEndpoint.class);
    private final UserService userService;

    public UserEndpoint(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApplicationUserDetailDto> getCurrentUser() {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested profile data", user.getEmail(), user.getId());


        ApplicationUserDetailDto dto = userService.findApplicationUserById(user.getId());
        return ResponseEntity.ok(dto);
    }


    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApplicationUserDetailDto> updateCurrentUser(
        @RequestPart("user") ApplicationUserUpdateDto userData,
        @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) requested update of profile data", user.getEmail(), user.getId());


        ApplicationUser entity = userService.updateApplicationUserById(user.getId(), userData, image);
        ApplicationUserDetailDto dto = ApplicationUserMapper.entityToDetailDto(entity);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationUserDetailDto> getUserById(@PathVariable("id") int id) {
        LOGGER.info("Requested profile data of user with id: '{}'", id);


        ApplicationUserDetailDto dto = userService.findApplicationUserById(id);
        return ResponseEntity.ok(dto);
    }
}

