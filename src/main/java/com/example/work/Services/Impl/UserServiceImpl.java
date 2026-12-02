package com.example.work.Services.Impl;

import com.example.work.Models.Dto.UserModelDto;
import com.example.work.Models.Entities.UserModel;
import com.example.work.Services.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Override
    public UserModel getUserBydocument(String document) {
        return null;
    }

    @Override
    public UserModel createUser(UserModel document) {
        return null;
    }

    @Override
    public UserModel updateUser(String document, UserModelDto userDTO) {
        return null;
    }

    @Override
    public Boolean deleteUser(String document) {
        return null;
    }
}
