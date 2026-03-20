package org.example.redbusbookingsystem.services;

import org.example.redbusbookingsystem.dto.BusDTO;
import org.example.redbusbookingsystem.entities.Bus;
import org.example.redbusbookingsystem.exceptions.BusNotFoundException;
import org.example.redbusbookingsystem.repository.BusRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BusService {
    private BusRepository busRepository;

    public BusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    public BusDTO addBus(Bus bus){
        busRepository.save(bus);
        return this.busToBusDTO(bus);
    }

    public List<BusDTO> viewAllBuses(){
        List<BusDTO> busDTOS = new ArrayList<>();
        busRepository.findAll().forEach(bus -> {
            BusDTO busDTO = this.busToBusDTO(bus);
            busDTOS.add(busDTO);
        });
        return busDTOS;
    }

    public BusDTO updateBus(Long id, Bus newBus){
        Bus currentBus = busRepository.findById(id).orElse(null);
        if( currentBus == null) throw new BusNotFoundException("Invalid Bus ID");

        if(newBus.getBusName() != null) currentBus.setBusName(newBus.getBusName());
        if(newBus.getBusNo() != null) currentBus.setBusNo(newBus.getBusNo());
        if(newBus.getDestination() != null) currentBus.setDestination(newBus.getDestination());
        if(newBus.getSource() != null) currentBus.setSource(newBus.getSource());
        if(newBus.getTotalSeats() != null) currentBus.setTotalSeats(newBus.getTotalSeats());
        if(newBus.getAvailableSeats() != null) currentBus.setAvailableSeats(newBus.getAvailableSeats());
        if(newBus.getFare() != null) currentBus.setFare(newBus.getFare());
        busRepository.save(currentBus);
        return this.busToBusDTO(currentBus);
    }

    public BusDTO busToBusDTO(Bus bus){
        return new BusDTO(bus.getId(), bus.getBusName(), bus.getBusNo(), bus.getSource(), bus.getDestination(), bus.getTotalSeats(), bus.getAvailableSeats(), bus.getFare());
    }

    public String deleteBus(Long id){
        Bus currentBus = busRepository.findById(id).orElse(null);
        if( currentBus == null) throw new BusNotFoundException("Invalid Bus ID");

        busRepository.delete(currentBus);
        return "Bus deleted Successfully";
    }

    public Bus getBusById(Long id){
        return busRepository.findById(id).orElse(null);
    }

    public void saveBus(Bus bus){
        busRepository.save(bus);
    }
}
