package com.example.backend.controller;

import com.example.backend.model.house.House;
import com.example.backend.model.house.HouseCreateRequest;
import com.example.backend.repository.HouseRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/house")
public class HouseController {

    private final HouseRepository houseRepository;

    public HouseController(HouseRepository houseRepository) {
        this.houseRepository = houseRepository;
    }

    //Create
    @PostMapping
    public House createHouse(@RequestBody HouseCreateRequest request) {
        House house = new House();
        Optional<House> temp = houseRepository.findByAddress(request.getAddress());
        if(temp.isPresent())
            throw new RuntimeException("Cannot create house as another house with same address already exists");
        house.setAddress(request.getAddress());
        house.setName(request.getName());
        house.setGreek(request.getGreek());
        houseRepository.save(house);
        return house;
    }

    //Read all
    @GetMapping
    public List<House> getAllHouse() {return houseRepository.findAll();}

    //Read
    @GetMapping("/{ID}")
    public House getHouseById(@PathVariable Long ID) {
        Optional<House> house = houseRepository.findById(ID);
        return house.orElseThrow(() -> new RuntimeException("House with ID " + ID + " not found"));
    }

    //Update
    @PutMapping("/{ID}")
    public House updateHouse(@PathVariable Long ID, @RequestBody HouseCreateRequest request) {
        House house = houseRepository.findById(ID).orElseThrow(() -> new RuntimeException("House with ID " + ID + " not found"));



        if (request.getAddress() != null) {
            Optional<House> temp = houseRepository.findByAddress(request.getAddress());
            if(temp.isPresent())
                throw new RuntimeException("Cannot change house address as another house with same address already exists");
            house.setAddress(request.getAddress());
        }
        if (request.getGreek() != null) {house.setGreek(request.getGreek());}
        if (request.getName() != null) {house.setName(request.getName());}
        houseRepository.save(house);
        return house;
    }

    //Delete
    @DeleteMapping("/{ID}")
    public void deleteHouse(@PathVariable Long ID) {
        houseRepository.deleteById(ID);
    }
}

