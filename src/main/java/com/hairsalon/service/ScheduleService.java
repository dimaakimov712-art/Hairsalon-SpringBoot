package com.hairsalon.service;

import com.hairsalon.model.MasterSchedule;
import com.hairsalon.model.User;
import com.hairsalon.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;

    public List<MasterSchedule> findByMaster(User master) {
        return scheduleRepository.findByMaster(master);
    }

    public List<MasterSchedule> findAvailableByMaster(User master) {
        return scheduleRepository.findByMasterAndIsAvailable(master, true);
    }

    public MasterSchedule save(MasterSchedule schedule) {
        return scheduleRepository.save(schedule);
    }

    public Optional<MasterSchedule> findById(Long id) {
        return scheduleRepository.findById(id);
    }

    public void delete(Long id) {
        scheduleRepository.deleteById(id);
    }

    public List<MasterSchedule> findAll() {
        return scheduleRepository.findAll();
    }
}

