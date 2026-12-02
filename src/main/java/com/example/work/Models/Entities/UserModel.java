package com.example.work.Models.Entities;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

@Entity

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@Table(name = "usuario")
public class UserModel {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(updatable = false, nullable = false, length = 150, unique = true)
    private String id;

    @Column(updatable = false, nullable = false, length = 20, unique = true)
    private String document;

    @Column ( nullable = false, length = 150)
    private String name;

    @Column ( nullable = false, length = 120)
    private String email;

    @Column(nullable = false, length = 10, unique = true)
    private String phone;

}
