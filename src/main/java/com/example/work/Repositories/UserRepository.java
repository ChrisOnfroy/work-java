package com.example.work.Repositories;

import com.example.work.Models.Entities.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<UserModel, String> {
    UserModel findByUsername(String username);

    Optional<UserModel> findByDocument(String document);

}
