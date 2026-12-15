package x.team.loco_crew_dispatcher.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import x.team.loco_crew_dispatcher.dto.UserDto;
import x.team.loco_crew_dispatcher.dto.UserUpdateDto;
import x.team.loco_crew_dispatcher.security.entity.Account;
import x.team.loco_crew_dispatcher.service.UserService;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;


    @GetMapping()
    public ResponseEntity<Page<UserDto>> findAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size,
            @RequestParam(defaultValue = "fullName") String sortBy) {

        if (page < 0) page = 0;
        if (size < 1 || size > 50) size = 7;

        return ResponseEntity.ok((userService.getUserPage(page, size, sortBy)));
    }

    @GetMapping("/current")
    public ResponseEntity<UserDto> getUserFullName(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof Account)) {    //.:: endpoint is open
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(userService.getUser(auth.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateDto userUpdateDto,
            @AuthenticationPrincipal Account account
    ) {
        UserDto updated = userService.updateUser(id, userUpdateDto, account);
        return ResponseEntity.ok(updated);
    }

}
