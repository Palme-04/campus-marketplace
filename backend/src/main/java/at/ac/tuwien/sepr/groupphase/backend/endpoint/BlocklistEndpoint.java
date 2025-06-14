package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserStatus;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.service.BlocklistService;

import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/blocklist")
public class BlocklistEndpoint {
    private final BlocklistService service;
    private final UserService userService;

    private static final Logger LOGGER = LoggerFactory.getLogger(BlocklistEndpoint.class);

    public BlocklistEndpoint(BlocklistService service, UserService userService) {
        this.service = service;
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public List<ApplicationUser> getBlocklist() {
        //        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        //        ApplicationUser user = userService.findApplicationUserByEmail(username);
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) is retrieving all blocked users from his blocklist", user.getEmail(), user.getId());

        int userId = user.getId();

        return service.getAllBlocklistEntriesByUser(userId);
    }

    @GetMapping("/{blockId:[-]?[0-9]+}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Boolean> isUserBlocked(@PathVariable("blockId") int blockId) {
        //        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        //        ApplicationUser user = userService.findApplicationUserByEmail(username);
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) is retrieving if user with id blockid is on users block list", user.getEmail(), user.getId());

        int userId = user.getId();

        return service.getBlocklistEntryByIds(userId, blockId) != 0 ? new ResponseEntity<>(true, HttpStatus.OK) : new ResponseEntity<>(false, HttpStatus.OK);
    }

    @PostMapping("/{blockId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> addUserToBlocklist(@PathVariable("blockId") int blockId) {
        //        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        //        ApplicationUser user = userService.findApplicationUserByEmail(username);
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) is adding an user to his blocklist", user.getEmail(), user.getId());

        if (userService.findApplicationUserById(blockId).status() != UserStatus.ACTIVE) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You cannot block an inactive or banned user.");
        }

        int userId = user.getId();

        service.createBlocklistEntry(userId, blockId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{blockId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteUserFromBlocklist(@PathVariable("blockId") int blockId) {
        //        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        //        ApplicationUser user = userService.findApplicationUserByEmail(username);
        ApplicationUser user = (ApplicationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        LOGGER.info("Authenticated user '{}' (ID: {}) is removing an user from his blocklist", user.getEmail(), user.getId());

        if (userService.findApplicationUserById(blockId).status() != UserStatus.ACTIVE) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You cannot unblock an inactive or banned user.");
        }

        int userId = user.getId();
        service.deleteBlocklistEntry(userId, blockId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


}
