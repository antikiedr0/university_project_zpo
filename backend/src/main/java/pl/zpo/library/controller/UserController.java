package pl.zpo.library.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.zpo.library.dto.UserResponse;
import pl.zpo.library.mapper.UserMapper;
import pl.zpo.library.security.UserPrincipal;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserMapper userMapper;

    public UserController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    // profil zalogowanego uzytkownika (FR-03)
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal UserPrincipal principal) {
        return userMapper.toResponse(principal.getUser());
    }
}
