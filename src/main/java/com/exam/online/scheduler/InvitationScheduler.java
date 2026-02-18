package com.exam.online.scheduler;

import com.exam.online.service.TestInvitationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InvitationScheduler {
    
    private final TestInvitationService invitationService;
    
    /**
     * Expire old invitations every hour
     */
    @Scheduled(cron = "0 0 * * * *")
    public void expireOldInvitations() {
        log.info("Running scheduled task: Expire old invitations");
        try {
            invitationService.expireOldInvitations();
        } catch (Exception e) {
            log.error("Error expiring invitations", e);
        }
    }
}
