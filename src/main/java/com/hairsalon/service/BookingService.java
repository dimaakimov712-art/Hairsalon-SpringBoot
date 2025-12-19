package com.hairsalon.service;

import com.hairsalon.model.Booking;
import com.hairsalon.model.User;
import com.hairsalon.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;

    public Booking create(Booking booking) {
        return bookingRepository.save(booking);
    }

    public List<Booking> findByClient(User client) {
        return bookingRepository.findByClient(client);
    }

    public List<Booking> findByMaster(User master) {
        return bookingRepository.findByMaster(master);
    }

    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    public Booking confirm(Long id) {
        Booking booking = bookingRepository.findById(id).orElseThrow();
        booking.setStatus("confirmed");
        return bookingRepository.save(booking);
    }

    public Booking cancel(Long id) {
        Booking booking = bookingRepository.findById(id).orElseThrow();
        booking.setStatus("cancelled");
        return bookingRepository.save(booking);
    }

    public void delete(Long id) {
        bookingRepository.deleteById(id);
    }

    public List<Booking> findPendingByMaster(User master) {
        return bookingRepository.findByMasterAndStatus(master, "pending");
    }
}

