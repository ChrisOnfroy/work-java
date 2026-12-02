package com.example.work.Services.Impl;

import com.example.work.Models.Dto.UserModelDto;
import com.example.work.Models.Entities.UserModel;
import com.example.work.Repositories.UserRepository;
import com.example.work.Services.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserModel getUserBydocument(String document) {
        return userRepository.findByDocument(document)
                .orElseThrow(() -> notFound(document));
    }

    @Override
    @Transactional
    public UserModel createUser(UserModel user) {
        if (userRepository.findByDocument(user.getDocument()).isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario con el documento " + user.getDocument());
        }
        // El id lo genera la base de datos (UUID), se ignora cualquiera que venga en la entidad.
        user.setId(null);
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public UserModel updateUser(String document, UserModelDto userDTO) {
        UserModel user = userRepository.findByDocument(document)
                .orElseThrow(() -> notFound(document));

        // El documento no se modifica (updatable = false); solo se actualiza lo que llega.
        if (userDTO.getName() != null) {
            user.setName(userDTO.getName());
        }
        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getPhone() != null) {
            user.setPhone(userDTO.getPhone());
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public Boolean deleteUser(String document) {
        return userRepository.findByDocument(document)
                .map(user -> {
                    userRepository.delete(user);
                    return true;
                })
                .orElse(false);
    }

    private EntityNotFoundException notFound(String document) {
        return new EntityNotFoundException("No existe un usuario con el documento " + document);
    }
}
