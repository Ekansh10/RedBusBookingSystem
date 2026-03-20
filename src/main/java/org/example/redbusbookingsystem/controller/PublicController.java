package org.example.redbusbookingsystem.controller;

import org.example.redbusbookingsystem.dto.BusDTO;
import org.example.redbusbookingsystem.services.BusService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PublicController {
    private final BusService busService;

    public PublicController(BusService busService) {
        this.busService = busService;
    }

    @GetMapping("/viewallbus")
    public List<BusDTO> viewAllBuses(){
        return busService.viewAllBuses();
    }
}
