package org.example.redbusbookingsystem.controller;

import org.example.redbusbookingsystem.dto.BusDTO;
import org.example.redbusbookingsystem.entities.Bus;
import org.example.redbusbookingsystem.services.BusService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private BusService busService;

    public AdminController(BusService busService) {
        this.busService = busService;
    }

    @GetMapping("/")
    public String helloAdmin(){
        return "Hello Admin";
    }

    @PostMapping("/addbus")
    public BusDTO addBus(@RequestBody Bus bus){
        return busService.addBus(bus);
    }


    @PatchMapping("/updatebus/{id}")
    public BusDTO updateBus(@PathVariable("id") Long id, @RequestBody Bus bus){
        return busService.updateBus(id, bus);
    }

    @DeleteMapping("/deletebus/{id}")
    public String deleteBus(@PathVariable("id") Long id){
        return busService.deleteBus(id);
    }
}
