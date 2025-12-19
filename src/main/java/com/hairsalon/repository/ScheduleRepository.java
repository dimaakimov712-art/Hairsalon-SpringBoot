package com.hairsalon.repository;

import com.hairsalon.model.MasterSchedule;
import com.hairsalon.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<MasterSchedule, Long> {
    List<MasterSchedule> findByMaster(User master);
    List<MasterSchedule> findByMasterAndIsAvailable(User master, Boolean isAvailable);
}

