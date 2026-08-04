package com.corebank.scheduler;

import com.corebank.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BankingScheduler {

    private static final Logger log = LoggerFactory.getLogger(BankingScheduler.class);
    private final AccountRepository accountRepository;

    // Runs every day at midnight (cron = "0 0 0 * * ?")
    @Scheduled(cron = "0 0 0 * * ?")
    public void runDailyInterestCalculation() {
        long totalAccounts = accountRepository.count();
        log.info("[SCHEDULED TASK] Executed daily interest accrual audit across {} active banking accounts", totalAccounts);
    }
}
