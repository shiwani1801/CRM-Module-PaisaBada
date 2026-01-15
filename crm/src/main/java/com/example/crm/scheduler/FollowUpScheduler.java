package com.example.crm.scheduler;

import com.example.crm.entity.Lead;
import com.example.crm.enumClass.LeadStage;
import com.example.crm.repository.LeadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FollowUpScheduler {

    private final LeadRepository leadRepository;

    @Scheduled(cron = "0 */1 * * * *")
    public void markFollowUpDueLeads() {

        System.out.println("⏰ Scheduler running...");

        List<Lead> leads = leadRepository
                .findByFollowUpDateBeforeAndStageNot(
                        LocalDateTime.now(),
                        LeadStage.CLOSED
                );

        for (Lead lead : leads) {
            if (!Boolean.TRUE.equals(lead.getFollowUpDue())) {
                lead.setFollowUpDue(true);
                leadRepository.save(lead);
                System.out.println("🔔 Follow-up due: " + lead.getName());
            }
        }
    }
}
