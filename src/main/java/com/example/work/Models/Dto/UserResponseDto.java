package com.example.work.Models.Dto;

import com.example.work.Models.Entities.UserModel;

public record UserResponseDto(
        String id,
        String document,
        String name,
        String email,
        String phone
) {

    public static UserResponseDto from(UserModel user) {
        return new UserResponseDto(
                user.getId(),
                user.getDocument(),
                user.getName(),
                user.getEmail(),
                user.getPhone());
    }
}
