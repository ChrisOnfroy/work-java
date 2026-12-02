package com.example.work.Models.Dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class UserModelDto {
    private String document;
    private String name;
    private String email;
    private String phone;
}
