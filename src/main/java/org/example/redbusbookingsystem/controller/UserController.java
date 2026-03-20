package org.example.redbusbookingsystem.controller;

import jakarta.servlet.http.HttpSession;
import org.example.redbusbookingsystem.dto.BookingResponseDTO;
import org.example.redbusbookingsystem.dto.PassengerDTO;
import org.example.redbusbookingsystem.dto.PassengerResponseDTO;
import org.example.redbusbookingsystem.entities.Booking;
import org.example.redbusbookingsystem.services.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    private final BookingService bookingService;

    public UserController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/")
    public String helloUser(){
        return "Hello user";
    }

    @PostMapping("/createbooking")
    public ResponseEntity<String> createBooking(HttpSession httpSession, @RequestParam("busId") Long busId){
        Long userId = (Long) httpSession.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Session invalid or expired. Please log in again.");
        }

        boolean isBooked = bookingService.createBooking(userId, busId);

        if (isBooked) {
            return ResponseEntity.ok("Booking created successfully for Bus ID: " + busId);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Failed to create booking. Bus might be full or unavailable.");
        }
    }

    @PostMapping("/addpassenger")
    public ResponseEntity<String> addPassenger(HttpSession httpSession, @RequestParam("bookingId") Long bookingId, @RequestBody PassengerDTO passengerDTO) {

        Long userId = (Long) httpSession.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Session invalid or expired. Please log in again.");
        }

        bookingService.addPassenger(userId, bookingId, passengerDTO);
        return ResponseEntity.ok("Passenger '" + passengerDTO.getName() + "' added successfully to Booking ID: " + bookingId);

    }

    @GetMapping("/getallbookings")
    public ResponseEntity<?> getAllBookings(HttpSession httpSession) {
        Long userId = (Long) httpSession.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Session invalid or expired. Please log in again.");
        }

        List<BookingResponseDTO> userBookings = bookingService.getBookingsByUserId(userId);

        return ResponseEntity.ok(userBookings);
    }

    // booking cancellation (remove all passengers and update available seats)
    // remove passenger and update available seats

    @GetMapping("/getpassengers")
    public ResponseEntity<?> getPassengersForBooking(HttpSession httpSession, @RequestParam("bookingId") Long bookingId) {

        Long userId = (Long) httpSession.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Session invalid or expired. Please log in again.");
        }

        List<PassengerResponseDTO> passengers = bookingService.getPassengersByBookingId(userId, bookingId);
        return ResponseEntity.ok(passengers);

    }

    @DeleteMapping("/deletebooking")
    public ResponseEntity<?> deleteBooking(HttpSession httpSession, @RequestParam("bookingId") Long bookingId){
        Long userId = (Long) httpSession.getAttribute("userId");
        if(userId == null)
        {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Session invalid or expired. Please log in again.");
        }
        if(bookingService.deleteBooking(userId, bookingId)) return ResponseEntity.ok("Booking Deleted Successfully");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Booking not deleted!!");
    }


    @DeleteMapping("/deletepassenger")
    public ResponseEntity<?> deletePassenger(HttpSession httpSession, @RequestParam("bookingId") Long bookingId, @RequestParam("passengerId") Long passengerId){
        Long userId = (Long) httpSession.getAttribute("userId");
        if(userId == null)
        {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Session invalid or expired. Please log in again.");
        }

        if(bookingService.deletePassenger(bookingId,passengerId,userId)) return ResponseEntity.ok("Passenger Deleted Successfully");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Passenger not deleted!!");
    }
}