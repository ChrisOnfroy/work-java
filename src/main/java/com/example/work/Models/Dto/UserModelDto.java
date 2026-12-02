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
    public String id;
    public String document;
    public String name;
    public String email;
    public String phone;
}
