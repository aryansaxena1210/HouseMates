package com.example.backend.repository;

import com.example.backend.model.event.Event;
import com.example.backend.model.house.House;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HouseRepository extends JpaRepository<House, Long> {
    Optional<House> findByAddress(String address);
}

