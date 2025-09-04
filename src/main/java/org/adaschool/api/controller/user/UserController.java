package org.adaschool.api.controller.user;

import org.adaschool.api.data.user.UserEntity;
import org.adaschool.api.data.user.UserService;
import org.adaschool.api.exception.UserWithEmailAlreadyRegisteredException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/users")
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserEntity> getUserById(@PathVariable String id) {
        return userService.findById(id)
                .map(u -> ResponseEntity.ok(u))  // evita ambigüedad con method ref
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<UserEntity> createUser(@RequestBody UserDto userDto) {
        // ¿email ya existe?
        if (userService.findByEmail(userDto.getEmail()).isPresent()) {
            throw new UserWithEmailAlreadyRegisteredException();
        }
        // crear entidad con password hasheado
        UserEntity toSave = new UserEntity(
                userDto.getName(),
                userDto.getEmail(),
                passwordEncoder.encode(userDto.getPassword())
        );
        // si tu entidad tiene lastName con setter, puedes hacer:
        // toSave.setLastName(userDto.getLastName());

        UserEntity saved = userService.save(toSave);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteUser(@PathVariable String id) {
        return userService.findById(id)
                .map(u -> {
                    userService.delete(u);
                    return ResponseEntity.ok(Boolean.TRUE);
                })
                .orElseGet(() -> ResponseEntity.ok(Boolean.FALSE));
    }
}
