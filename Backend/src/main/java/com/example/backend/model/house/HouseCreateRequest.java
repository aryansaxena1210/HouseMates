package com.example.backend.model.house;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class HouseCreateRequest {
    private String name;
    private String address;
    private Boolean greek;
}
