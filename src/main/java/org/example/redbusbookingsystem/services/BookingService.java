package org.example.redbusbookingsystem.services;

import org.example.redbusbookingsystem.dto.BookingResponseDTO;
import org.example.redbusbookingsystem.dto.PassengerDTO;
import org.example.redbusbookingsystem.dto.PassengerResponseDTO;
import org.example.redbusbookingsystem.entities.Booking;
import org.example.redbusbookingsystem.entities.Bus;
import org.example.redbusbookingsystem.entities.Passenger;
import org.example.redbusbookingsystem.entities.User;
import org.example.redbusbookingsystem.exceptions.BookingNotFoundException;
import org.example.redbusbookingsystem.exceptions.BusNotFoundException;
import org.example.redbusbookingsystem.exceptions.PassengerNotFoundException;
import org.example.redbusbookingsystem.exceptions.SeatNotAvailableException;
import org.example.redbusbookingsystem.repository.BookingRepository;
import org.example.redbusbookingsystem.repository.PassengerRepository;
import org.example.redbusbookingsystem.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BusService busService;
    private final UserRepository userRepository;
    private final PassengerRepository passengerRepository;

    public BookingService(BookingRepository bookingRepository, BusService busService, UserRepository userRepository, PassengerRepository passengerRepository) {
        this.bookingRepository = bookingRepository;
        this.busService = busService;
        this.userRepository = userRepository;
        this.passengerRepository = passengerRepository;
    }

    @Transactional
    public boolean createBooking(Long userId, Long busId){
        Bus bus = busService.getBusById(busId);
        if(bus == null) throw new BusNotFoundException("Invalid Bus ID");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        Booking booking = new Booking(Date.valueOf(LocalDate.now()), bus, user);
        bookingRepository.save(booking);
        return true;
    }

    public List<BookingResponseDTO> getBookingsByUserId(Long userId) {
        List<Booking> bookings = bookingRepository.findByUserId(userId);

        return bookings.stream().map(booking -> {
            BookingResponseDTO dto = new BookingResponseDTO();
            dto.setBookingId(booking.getId());
            dto.setDate(booking.getDate());

            Bus bus = booking.getBus();
            if (bus != null) {
                dto.setBusName(bus.getBusName());
                dto.setBusNo(bus.getBusNo());
                dto.setSource(bus.getSource());
                dto.setDestination(bus.getDestination());
                dto.setFare(bus.getFare());
            }

            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public boolean addPassenger(Long userId, Long bookingId, PassengerDTO passengerDto) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Invalid Booking id"));

        if (!Objects.equals(booking.getUser().getId(), userId)) {
            throw new BookingNotFoundException("You do not have permission to modify this booking.");
        }

        Bus bookingBus = booking.getBus();

        if (bookingBus.getAvailableSeats() > 0) {
            bookingBus.setAvailableSeats(bookingBus.getAvailableSeats() - 1);
        } else {
            throw new SeatNotAvailableException("No Seats Available!!");
        }

        Passenger passenger = new Passenger(passengerDto.getName(), passengerDto.getPhone());

        booking.addPassenger(passenger);
        bookingRepository.save(booking);

        return true;
    }

    public List<PassengerResponseDTO> getPassengersByBookingId(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Invalid Booking id"));

        if (!Objects.equals(booking.getUser().getId(), userId)) {
            throw new BookingNotFoundException("You do not have permission to view this booking.");
        }

        return booking.getPassengerList().stream()
                .map(passenger -> {
                    PassengerResponseDTO dto = new PassengerResponseDTO();
                    dto.setId(passenger.getId());
                    dto.setName(passenger.getName());
                    dto.setPhone(passenger.getPhone());
                    return dto;
                })
                .collect(Collectors.toList());

    }


    @Transactional
    public boolean deleteBooking(Long userId, Long bookingId){
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Invalid Booking id"));

        if (!Objects.equals(booking.getUser().getId(), userId)) {
            throw new BookingNotFoundException("You do not have permission to view this booking.");
        }

        Bus currentBus = booking.getBus();
        int totalPassengers = booking.getPassengerList().size();
        bookingRepository.delete(booking);
        currentBus.setAvailableSeats(currentBus.getAvailableSeats()+totalPassengers);
        busService.saveBus(currentBus);
        return true;
    }

    @Transactional
    public boolean deletePassenger(Long bookingId, Long passengerId, Long userId){
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Invalid Booking id"));

        if (!Objects.equals(booking.getUser().getId(), userId)) {
            throw new BookingNotFoundException("You do not have permission to view this booking.");
        }

        Passenger passenger = booking.getPassengerList().stream().filter(p -> p.getId().equals(passengerId)).findFirst()
                .orElseThrow(() -> new PassengerNotFoundException("Passenger does not exists in this booking"));

        booking.getPassengerList().remove(passenger);
        passenger.getBookings().remove(booking);

        passengerRepository.delete(passenger);

        Bus currentBus = booking.getBus();
        currentBus.setAvailableSeats(currentBus.getAvailableSeats()+1);
        busService.saveBus(currentBus);
        return true;
    }
}