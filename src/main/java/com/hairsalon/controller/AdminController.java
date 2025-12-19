package com.hairsalon.controller;

import com.hairsalon.model.Service;
import com.hairsalon.model.User;
import com.hairsalon.model.Booking;
import com.hairsalon.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserService userService;
    private final SalonService salonService;
    private final BookingService bookingService;
    private final ReviewService reviewService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<User> users = userService.findAll();
        List<Booking> bookings = bookingService.findAll();
        
        model.addAttribute("users", users);
        model.addAttribute("services", salonService.findAll());
        model.addAttribute("bookings", bookings);
        model.addAttribute("reviews", reviewService.findAll());
        
        // Статистика
        model.addAttribute("totalUsers", users.size());
        model.addAttribute("totalClients", users.stream().filter(u -> "CLIENT".equals(u.getRole())).count());
        model.addAttribute("totalMasters", users.stream().filter(u -> "MASTER".equals(u.getRole())).count());
        model.addAttribute("totalBookings", bookings.size());
        model.addAttribute("confirmedBookings", bookings.stream().filter(b -> "confirmed".equals(b.getStatus())).count());
        model.addAttribute("pendingBookings", bookings.stream().filter(b -> "pending".equals(b.getStatus())).count());
        
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String search,
                        @RequestParam(required = false, defaultValue = "name") String sort,
                        @RequestParam(required = false, defaultValue = "asc") String order,
                        Model model) {
        List<User> users = userService.findAll();
        
        // Поиск
        if (search != null && !search.isEmpty()) {
            String searchLower = search.toLowerCase();
            users = users.stream()
                .filter(u -> u.getUsername().toLowerCase().contains(searchLower) ||
                            (u.getFirstName() != null && u.getFirstName().toLowerCase().contains(searchLower)) ||
                            (u.getLastName() != null && u.getLastName().toLowerCase().contains(searchLower)) ||
                            (u.getEmail() != null && u.getEmail().toLowerCase().contains(searchLower)))
                .collect(Collectors.toList());
        }
        
        // Сортировка
        Comparator<User> comparator = switch (sort) {
            case "username" -> Comparator.comparing(User::getUsername, Comparator.nullsLast(String::compareToIgnoreCase));
            case "email" -> Comparator.comparing(User::getEmail, Comparator.nullsLast(String::compareToIgnoreCase));
            case "role" -> Comparator.comparing(User::getRole, Comparator.nullsLast(String::compareToIgnoreCase));
            default -> Comparator.comparing(u -> (u.getFirstName() + " " + u.getLastName()), Comparator.nullsLast(String::compareToIgnoreCase));
        };
        
        if ("desc".equals(order)) {
            comparator = comparator.reversed();
        }
        users = users.stream().sorted(comparator).collect(Collectors.toList());
        
        model.addAttribute("users", users);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("order", order);
        return "admin/users";
    }

    @GetMapping("/users/new")
    public String newUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/user-form";
    }

    @PostMapping("/users")
    public String createUser(@ModelAttribute User user, @RequestParam String password) {
        user.setPasswordHash(passwordEncoder.encode(password));
        userService.save(user);
        return "redirect:/admin/users?created";
    }

    @GetMapping("/users/{id}/edit")
    public String editUserForm(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.findById(id).orElseThrow());
        return "admin/user-form";
    }

    @PostMapping("/users/{id}")
    public String updateUser(@PathVariable Long id, @ModelAttribute User user) {
        User existing = userService.findById(id).orElseThrow();
        existing.setFirstName(user.getFirstName());
        existing.setLastName(user.getLastName());
        existing.setEmail(user.getEmail());
        existing.setPhone(user.getPhone());
        existing.setRole(user.getRole());
        userService.save(existing);
        return "redirect:/admin/users?updated";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return "redirect:/admin/users?deleted";
    }

    @GetMapping("/services")
    public String services(@RequestParam(required = false) String search,
                          @RequestParam(required = false, defaultValue = "name") String sort,
                          @RequestParam(required = false, defaultValue = "asc") String order,
                          Model model) {
        List<Service> services = salonService.findAll();
        
        // Поиск
        if (search != null && !search.isEmpty()) {
            String searchLower = search.toLowerCase();
            services = services.stream()
                .filter(s -> s.getName().toLowerCase().contains(searchLower) ||
                            (s.getDescription() != null && s.getDescription().toLowerCase().contains(searchLower)))
                .collect(Collectors.toList());
        }
        
        // Сортировка
        Comparator<Service> comparator = switch (sort) {
            case "price" -> Comparator.comparing(Service::getPrice);
            case "duration" -> Comparator.comparing(Service::getDuration);
            default -> Comparator.comparing(Service::getName, String::compareToIgnoreCase);
        };
        
        if ("desc".equals(order)) {
            comparator = comparator.reversed();
        }
        services = services.stream().sorted(comparator).collect(Collectors.toList());
        
        model.addAttribute("services", services);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("order", order);
        return "admin/services";
    }

    @GetMapping("/services/new")
    public String newServiceForm(Model model) {
        model.addAttribute("service", new Service());
        return "admin/service-form";
    }

    @PostMapping("/services")
    public String createService(@RequestParam String name,
                                @RequestParam String description,
                                @RequestParam BigDecimal price,
                                @RequestParam Integer duration) {
        Service service = new Service();
        service.setName(name);
        service.setDescription(description);
        service.setPrice(price);
        service.setDuration(duration);
        salonService.save(service);
        return "redirect:/admin/services?created";
    }

    @GetMapping("/services/{id}/edit")
    public String editServiceForm(@PathVariable Long id, Model model) {
        model.addAttribute("service", salonService.findById(id).orElseThrow());
        return "admin/service-form";
    }

    @PostMapping("/services/{id}")
    public String updateService(@PathVariable Long id,
                                @RequestParam String name,
                                @RequestParam String description,
                                @RequestParam BigDecimal price,
                                @RequestParam Integer duration) {
        Service service = salonService.findById(id).orElseThrow();
        service.setName(name);
        service.setDescription(description);
        service.setPrice(price);
        service.setDuration(duration);
        salonService.save(service);
        return "redirect:/admin/services?updated";
    }

    @PostMapping("/services/{id}/delete")
    public String deleteService(@PathVariable Long id) {
        salonService.delete(id);
        return "redirect:/admin/services?deleted";
    }

    @GetMapping("/bookings")
    public String bookings(@RequestParam(required = false) String search,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false, defaultValue = "date") String sort,
                          @RequestParam(required = false, defaultValue = "desc") String order,
                          Model model) {
        List<Booking> bookings = bookingService.findAll();
        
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
                            b.getMaster().getFirstName().toLowerCase().contains(searchLower) ||
                            b.getMaster().getLastName().toLowerCase().contains(searchLower) ||
                            b.getService().getName().toLowerCase().contains(searchLower))
                .collect(Collectors.toList());
        }
        
        // Сортировка
        Comparator<Booking> comparator = switch (sort) {
            case "client" -> Comparator.comparing(b -> b.getClient().getFirstName() + " " + b.getClient().getLastName());
            case "master" -> Comparator.comparing(b -> b.getMaster().getFirstName() + " " + b.getMaster().getLastName());
            case "service" -> Comparator.comparing(b -> b.getService().getName());
            case "status" -> Comparator.comparing(Booking::getStatus);
            default -> Comparator.comparing(Booking::getBookingTime);
        };
        
        if ("desc".equals(order)) {
            comparator = comparator.reversed();
        }
        bookings = bookings.stream().sorted(comparator).collect(Collectors.toList());
        
        model.addAttribute("bookings", bookings);
        model.addAttribute("search", search);
        model.addAttribute("status", status);
        model.addAttribute("sort", sort);
        model.addAttribute("order", order);
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/confirm")
    public String confirmBooking(@PathVariable Long id) {
        bookingService.confirm(id);
        return "redirect:/admin/bookings?confirmed";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id) {
        bookingService.cancel(id);
        return "redirect:/admin/bookings?cancelled";
    }

    @PostMapping("/bookings/{id}/delete")
    public String deleteBooking(@PathVariable Long id) {
        bookingService.delete(id);
        return "redirect:/admin/bookings?deleted";
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        List<User> users = userService.findAll();
        List<Booking> bookings = bookingService.findAll();
        
        model.addAttribute("totalUsers", users.size());
        model.addAttribute("totalClients", users.stream().filter(u -> "CLIENT".equals(u.getRole())).count());
        model.addAttribute("totalMasters", users.stream().filter(u -> "MASTER".equals(u.getRole())).count());
        model.addAttribute("totalAdmins", users.stream().filter(u -> "ADMIN".equals(u.getRole())).count());
        model.addAttribute("totalBookings", bookings.size());
        model.addAttribute("confirmedBookings", bookings.stream().filter(b -> "confirmed".equals(b.getStatus())).count());
        model.addAttribute("pendingBookings", bookings.stream().filter(b -> "pending".equals(b.getStatus())).count());
        model.addAttribute("cancelledBookings", bookings.stream().filter(b -> "cancelled".equals(b.getStatus())).count());
        model.addAttribute("totalServices", salonService.findAll().size());
        model.addAttribute("totalReviews", reviewService.findAll().size());
        
        return "admin/statistics";
    }
}
