package org.adaschool.api.controller.auth;

import org.adaschool.api.controller.auth.LoginDto;
import org.adaschool.api.controller.auth.TokenDto;
import org.adaschool.api.data.user.UserEntity;
import org.adaschool.api.data.user.UserService;
import org.adaschool.api.exception.InvalidCredentialsException;
import org.adaschool.api.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/auth")
    public ResponseEntity<TokenDto> login(@RequestBody LoginDto req) {
        // buscar usuario por email (username)
        UserEntity user = userService.findByEmail(req.getUsername())
                .orElseThrow(InvalidCredentialsException::new);

        // verificar password con BCrypt
        if (!BCrypt.checkpw(req.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        // generar token con username + roles
        TokenDto token = jwtUtil.generateToken(user.getEmail(), user.getRoles());
        return ResponseEntity.ok(token);
    }
}
