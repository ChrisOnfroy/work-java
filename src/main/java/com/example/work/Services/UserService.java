package com.example.work.Services;

import com.example.work.Models.Dto.UserModelDto;
import com.example.work.Models.Entities.UserModel;

public interface UserService {
    UserModel getUserBydocument(String document);

    UserModel createUser(UserModel document);

    UserModel updateUser(String document, UserModelDto userDTO);

    Boolean deleteUser(String  document);
}
