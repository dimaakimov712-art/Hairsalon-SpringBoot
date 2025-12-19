package com.hairsalon.controller;

import com.hairsalon.model.Booking;
import com.hairsalon.model.MasterSchedule;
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
@RequestMapping("/master")
@RequiredArgsConstructor
public class MasterController {
    private final UserService userService;
    private final BookingService bookingService;
    private final ScheduleService scheduleService;
    private final ReviewService reviewService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User master = userService.findByUsername(auth.getName()).orElseThrow();
        model.addAttribute("user", master);
        model.addAttribute("bookings", bookingService.findByMaster(master));
        model.addAttribute("pendingBookings", bookingService.findPendingByMaster(master));
        model.addAttribute("reviews", reviewService.findByMaster(master));
        model.addAttribute("avgRating", reviewService.getAverageRating(master));
        return "master/dashboard";
    }

    @GetMapping("/bookings")
    public String bookings(@RequestParam(required = false) String search,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false, defaultValue = "date") String sort,
                          @RequestParam(required = false, defaultValue = "desc") String order,
                          Authentication auth, Model model) {
        User master = userService.findByUsername(auth.getName()).orElseThrow();
        List<Booking> bookings = bookingService.findByMaster(master);
        
        // Фильтр по статусу
        if (status != null && !status.isEmpty()) {
            bookings = bookings.stream()
                .filter(b -> b.getStatus().equals(status))
                .collect(Collectors.toList());
        }
        
        // Поиск
        if (search != null && !search.isEmpty()) {
            String searchLower = search.toLowerCase();
            bookings = bookings.stream()
                .filter(b -> b.getClient().getFirstName().toLowerCase().contains(searchLower) ||
                            b.getClient().getLastName().toLowerCase().contains(searchLower) ||
                            b.getService().getName().toLowerCase().contains(searchLower))
                .collect(Collectors.toList());
        }
        
        // Сортировка
        Comparator<Booking> comparator = switch (sort) {
            case "client" -> Comparator.comparing(b -> b.getClient().getFirstName() + " " + b.getClient().getLastName());
            case "service" -> Comparator.comparing(b -> b.getService().getName());
            case "status" -> Comparator.comparing(Booking::getStatus);
            default -> Comparator.comparing(Booking::getBookingTime);
        };
        
        if ("desc".equals(order)) {
            comparator = comparator.reversed();
        }
        bookings = bookings.stream().sorted(comparator).collect(Collectors.toList());
        
        model.addAttribute("user", master);
        model.addAttribute("bookings", bookings);
        model.addAttribute("search", search);
        model.addAttribute("status", status);
        model.addAttribute("sort", sort);
        model.addAttribute("order", order);
        return "master/bookings";
    }

    @PostMapping("/booking/{id}/confirm")
    public String confirmBooking(@PathVariable Long id) {
        bookingService.confirm(id);
        return "redirect:/master/dashboard?confirmed";
    }

    @PostMapping("/booking/{id}/cancel")
    public String cancelBooking(@PathVariable Long id) {
        bookingService.cancel(id);
        return "redirect:/master/dashboard?cancelled";
    }

    @GetMapping("/schedule")
    public String schedule(Authentication auth, Model model) {
        User master = userService.findByUsername(auth.getName()).orElseThrow();
        model.addAttribute("schedules", scheduleService.findByMaster(master));
        return "master/schedule";
    }

    @PostMapping("/schedule")
    public String addSchedule(@RequestParam String startTime,
                              @RequestParam String endTime,
                              Authentication auth) {
        User master = userService.findByUsername(auth.getName()).orElseThrow();
        MasterSchedule schedule = new MasterSchedule();
        schedule.setMaster(master);
        schedule.setStartTime(LocalDateTime.parse(startTime));
        schedule.setEndTime(LocalDateTime.parse(endTime));
        schedule.setIsAvailable(true);
        scheduleService.save(schedule);
        return "redirect:/master/schedule?added";
    }

    @PostMapping("/schedule/{id}/delete")
    public String deleteSchedule(@PathVariable Long id) {
        scheduleService.delete(id);
        return "redirect:/master/schedule?deleted";
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        User master = userService.findByUsername(auth.getName()).orElseThrow();
        model.addAttribute("user", master);
        return "master/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String firstName,
                                @RequestParam String lastName,
                                @RequestParam String email,
                                @RequestParam String phone,
                                Authentication auth) {
        User master = userService.findByUsername(auth.getName()).orElseThrow();
        master.setFirstName(firstName);
        master.setLastName(lastName);
        master.setEmail(email);
        master.setPhone(phone);
        userService.save(master);
        return "redirect:/master/profile?updated";
    }
}
