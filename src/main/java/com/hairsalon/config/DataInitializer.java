package com.hairsalon.config;

import com.hairsalon.model.Service;
import com.hairsalon.model.User;
import com.hairsalon.repository.ServiceRepository;
import com.hairsalon.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Создаём admin если его нет
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            admin.setFirstName("Admin");
            admin.setLastName("System");
            admin.setEmail("admin@salon.com");
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("master")) {
            User master = new User();
            master.setUsername("master");
            master.setPasswordHash(passwordEncoder.encode("master123"));
            master.setRole("MASTER");
            master.setFirstName("Анна");
            master.setLastName("Иванова");
            master.setEmail("anna@salon.com");
            master.setPhone("+7 999 123 4567");
            userRepository.save(master);
        }

        if (!userRepository.existsByUsername("master2")) {
            User master2 = new User();
            master2.setUsername("master2");
            master2.setPasswordHash(passwordEncoder.encode("master123"));
            master2.setRole("MASTER");
            master2.setFirstName("Елена");
            master2.setLastName("Смирнова");
            master2.setEmail("elena@salon.com");
            master2.setPhone("+7 999 234 5678");
            userRepository.save(master2);
        }

        if (!userRepository.existsByUsername("master3")) {
            User master3 = new User();
            master3.setUsername("master3");
            master3.setPasswordHash(passwordEncoder.encode("master123"));
            master3.setRole("MASTER");
            master3.setFirstName("Ольга");
            master3.setLastName("Козлова");
            master3.setEmail("olga@salon.com");
            master3.setPhone("+7 999 345 6789");
            userRepository.save(master3);
        }

        if (!userRepository.existsByUsername("client")) {
            User client = new User();
            client.setUsername("client");
            client.setPasswordHash(passwordEncoder.encode("client123"));
            client.setRole("CLIENT");
            client.setFirstName("Мария");
            client.setLastName("Петрова");
            client.setEmail("maria@mail.com");
            client.setPhone("+7 999 765 4321");
            userRepository.save(client);
        }

        // Добавляем услуги если их нет
        if (serviceRepository.count() == 0) {
            Service haircut = new Service();
            haircut.setName("Стрижка женская");
            haircut.setDescription("Профессиональная женская стрижка любой сложности");
            haircut.setPrice(new BigDecimal("1500.00"));
            haircut.setDuration(60);
            serviceRepository.save(haircut);

            Service coloring = new Service();
            coloring.setName("Окрашивание");
            coloring.setDescription("Окрашивание волос профессиональными красками");
            coloring.setPrice(new BigDecimal("3500.00"));
            coloring.setDuration(120);
            serviceRepository.save(coloring);

            Service styling = new Service();
            styling.setName("Укладка");
            styling.setDescription("Профессиональная укладка волос");
            styling.setPrice(new BigDecimal("800.00"));
            styling.setDuration(30);
            serviceRepository.save(styling);

            Service manicure = new Service();
            manicure.setName("Маникюр");
            manicure.setDescription("Классический маникюр с покрытием");
            manicure.setPrice(new BigDecimal("1200.00"));
            manicure.setDuration(45);
            serviceRepository.save(manicure);
        }
    }
}

