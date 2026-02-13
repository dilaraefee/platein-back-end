package com.example.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.model.User;

public interface UserRepository extends JpaRepository<User, Integer>{

    //Spring Data JPA, method isimlerini analiz ederek otomatik olarak SQL sorguları oluşturur. 
    //Bu, query derivation (sorgu türetme) olarak adlandırılır.
    Optional<User> findByEmail(String email);

    Optional<User> findById(Integer id);  

}
