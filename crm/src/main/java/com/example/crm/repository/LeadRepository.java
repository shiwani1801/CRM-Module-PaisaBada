package com.example.crm.repository;

import com.example.crm.entity.Lead;
import com.example.crm.enumClass.LeadStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {

//    boolean existsByPhone(String phone);
//
//    boolean existsByEmail(String email);
//
//    List<Lead> findByFollowUpDateBeforeAndStageNot(
//            LocalDateTime time,
//            LeadStage stage
//    );
//
//
//    List<Lead> findAllByOrderByFollowUpDateAsc();
//
//    Optional<Lead> findByPhone(String phone);





    Optional<Lead> findByPhone(String phone);

    boolean existsByPhone(String phone);
    boolean existsByEmail(String email);


    List<Lead> findAllByOrderByFollowUpDateAsc();

    List<Lead> findByFollowUpDateBeforeAndStageNot(
            LocalDateTime time, LeadStage stage);
}
