package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.model.Menu;

public interface MenuRepository extends JpaRepository<Menu, Long> {
    // Menü ID üzerinden arama zaten JpaRepository tarafından sağlanır
}
