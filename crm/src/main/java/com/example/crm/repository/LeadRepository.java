package com.example.crm.repository;

import com.example.crm.entity.Lead;
import com.example.crm.enumClass.LeadStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {
    Optional<Lead> findByPhone(String phone);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);


    List<Lead> findAllByOrderByFollowUpDateAsc();

    List<Lead> findByFollowUpDateBeforeAndStageNot(
            LocalDateTime time, LeadStage stage);



    @Query("""
SELECT l FROM Lead l
WHERE
(:name IS NULL OR :name = '' OR LOWER(l.name) LIKE LOWER(CONCAT('%', :name, '%')))
AND (:phone IS NULL OR :phone = '' OR l.phone LIKE CONCAT('%', :phone, '%'))
AND (:start IS NULL OR l.createdAt BETWEEN :start AND :end)
ORDER BY l.followUpDate ASC
""")
    List<Lead> searchLeads(

            String name,
            String phone,
            LocalDateTime start,
            LocalDateTime end
    );


//    @Query("""
//    SELECT l FROM Lead l
//    WHERE (:name IS NULL OR l.name LIKE %:name%)
//    AND (:phone IS NULL OR l.phone LIKE %:phone%)
//    AND (:start IS NULL OR l.createdAt BETWEEN :start AND :end)
//""")
//    Page<Lead> searchLeadsWithPagination(
//            String name,
//            String phone,
//            LocalDateTime start,
//            LocalDateTime end,
//            Pageable pageable
//    );




    @Query("""
SELECT l FROM Lead l
WHERE (:name IS NULL OR l.name LIKE %:name%)
AND (:phone IS NULL OR l.phone LIKE %:phone%)
AND (
    (:start IS NULL AND :end IS NULL)
    OR l.createdAt BETWEEN :start AND :end
)
ORDER BY l.createdAt DESC
""")
    Page<Lead> searchLeadsWithPagination(
            String name,
            String phone,
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    );

    List<Lead> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}