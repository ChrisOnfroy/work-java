package com.example.work.Controllers;

import com.example.work.Models.Dto.UserModelDto;
import com.example.work.Models.Dto.UserResponseDto;
import com.example.work.Models.Entities.UserModel;
import com.example.work.Services.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponseDto> create(@Valid @RequestBody UserModelDto request) {
        UserModel user = UserModel.builder()
                .document(request.getDocument())
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();

        UserModel created = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponseDto.from(created));
    }

    @GetMapping("/{document}")
    public ResponseEntity<UserResponseDto> getByDocument(@PathVariable String document) {
        return ResponseEntity.ok(UserResponseDto.from(userService.getUserBydocument(document)));
    }

    @PutMapping("/{document}")
    public ResponseEntity<UserResponseDto> update(@PathVariable String document,
                                                  @Valid @RequestBody UserModelDto request) {
        // El documento identifica al usuario y no se puede modificar.
        if (!document.equals(request.getDocument())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El documento del cuerpo no coincide con el de la ruta");
        }
        return ResponseEntity.ok(UserResponseDto.from(userService.updateUser(document, request)));
    }

    @DeleteMapping("/{document}")
    public ResponseEntity<Void> delete(@PathVariable String document) {
        if (!Boolean.TRUE.equals(userService.deleteUser(document))) {
            throw new EntityNotFoundException("No existe un usuario con el documento " + document);
        }
        return ResponseEntity.noContent().build();
    }
}
