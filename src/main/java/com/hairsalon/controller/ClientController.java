package com.hairsalon.controller;

import com.hairsalon.model.Booking;
import com.hairsalon.model.Review;
import com.hairsalon.model.User;
import com.hairsalon.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/client")
@RequiredArgsConstructor
public class ClientController {
    private final UserService userService;
    private final BookingService bookingService;
    private final SalonService salonService;
    private final ReviewService reviewService;
    private final ScheduleService scheduleService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User client = userService.findByUsername(auth.getName()).orElseThrow();
        model.addAttribute("user", client);
        model.addAttribute("bookings", bookingService.findByClient(client));
        return "client/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        User client = userService.findByUsername(auth.getName()).orElseThrow();
        model.addAttribute("user", client);
        return "client/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String firstName,
                                @RequestParam String lastName,
                                @RequestParam String email,
                                @RequestParam String phone,
                                Authentication auth) {
        User client = userService.findByUsername(auth.getName()).orElseThrow();
        client.setFirstName(firstName);
        client.setLastName(lastName);
        client.setEmail(email);
        client.setPhone(phone);
        userService.save(client);
        return "redirect:/client/profile?updated";
    }

    @GetMapping("/booking")
    public String bookingForm(Model model) {
        model.addAttribute("services", salonService.findAll());
        model.addAttribute("masters", userService.findAllMasters());
        return "client/booking";
    }

    @PostMapping("/booking")
    public String createBooking(@RequestParam Long serviceId,
                                @RequestParam Long masterId,
                                @RequestParam String bookingTime,
                                Authentication auth) {
        User client = userService.findByUsername(auth.getName()).orElseThrow();
        Booking booking = new Booking();
        booking.setClient(client);
        booking.setService(salonService.findById(serviceId).orElseThrow());
        booking.setMaster(userService.findById(masterId).orElseThrow());
        booking.setBookingTime(LocalDateTime.parse(bookingTime));
        booking.setStatus("pending");
        bookingService.create(booking);
        return "redirect:/client/dashboard?booked";
    }

    @GetMapping("/bookings")
    public String bookings(@RequestParam(required = false) String status,
                          @RequestParam(required = false, defaultValue = "date") String sort,
                          @RequestParam(required = false, defaultValue = "desc") String order,
                          Authentication auth, Model model) {
        User client = userService.findByUsername(auth.getName()).orElseThrow();
        List<Booking> bookings = bookingService.findByClient(client);
        
        // Фильтр по статусу
        if (status != null && !status.isEmpty()) {
            bookings = bookings.stream()
                .filter(b -> b.getStatus().equals(status))
                .collect(Collectors.toList());
        }
        
        // Сортировка
        Comparator<Booking> comparator = switch (sort) {
            case "service" -> Comparator.comparing(b -> b.getService().getName());
            case "master" -> Comparator.comparing(b -> b.getMaster().getFirstName());
            case "status" -> Comparator.comparing(Booking::getStatus);
            default -> Comparator.comparing(Booking::getBookingTime);
        };
        
        if ("desc".equals(order)) {
            comparator = comparator.reversed();
        }
        bookings = bookings.stream().sorted(comparator).collect(Collectors.toList());
        
        model.addAttribute("user", client);
        model.addAttribute("bookings", bookings);
        model.addAttribute("status", status);
        model.addAttribute("sort", sort);
        model.addAttribute("order", order);
        return "client/bookings";
    }

    @GetMapping("/reviews")
    public String reviews(Model model) {
        model.addAttribute("masters", userService.findAllMasters());
        return "client/reviews";
    }

    @PostMapping("/reviews")
    public String createReview(@RequestParam Long masterId,
                               @RequestParam Integer rating,
                               @RequestParam String reviewText,
                               Authentication auth) {
        User client = userService.findByUsername(auth.getName()).orElseThrow();
        Review review = new Review();
        review.setClient(client);
        review.setMaster(userService.findById(masterId).orElseThrow());
        review.setRating(rating);
        review.setReviewText(reviewText);
        reviewService.save(review);
        return "redirect:/client/reviews?success";
    }

    @PostMapping("/booking/{id}/cancel")
    public String cancelBooking(@PathVariable Long id) {
        bookingService.cancel(id);
        return "redirect:/client/dashboard?cancelled";
    }

    @GetMapping("/schedule")
    public String viewSchedule(Model model) {
        model.addAttribute("masters", userService.findAllMasters());
        model.addAttribute("schedules", scheduleService.findAll());
        return "client/schedule";
    }
}
