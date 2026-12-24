package com.example.springbootfilestorage.security.controller;

import com.example.springbootfilestorage.dto.user.UserDTO;
import com.example.springbootfilestorage.security.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller that exposes administrative user-management operations under the
 * {@code /admin} request path.
 * Operations that can fail because of invalid input or missing users return a
 * bad request response containing the error message. Successful operations return
 * the appropriate HTTP response status without exposing internal service details.
 *
 * @see UserService
 * @see UserDTO
 */

@RequestMapping("/admin")
@RestController
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDTO>> index() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @DeleteMapping("/delete/{userUuid}")
    public ResponseEntity<?> delete(@PathVariable UUID userUuid) {
        try {
            userService.deleteUser(userUuid);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/toggle_timeout/{userUuid}")
    public ResponseEntity<Void> toggleTimeout(@PathVariable UUID userUuid) {
        userService.toggleTimeout(userUuid);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/update_storage/{userUuid}")
    public ResponseEntity<?> updateStorage(
            @PathVariable UUID userUuid,
            @RequestParam double newStorage) {
        assert newStorage > 0 : "New storage allocation must be positive";
        assert newStorage >= 1000 : "New storage allocation must be at least 1000 MB";
        try {
            userService.updateStorage(userUuid, newStorage);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.noContent().build();
    }
}
