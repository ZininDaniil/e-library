package org.example.elibrary.scheduler;

import lombok.RequiredArgsConstructor;
import org.example.elibrary.entity.Loan;
import org.example.elibrary.model.LoanStatus;
import org.example.elibrary.repository.LoanRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LoanScheduler {

    private final LoanRepository loanRepository;

    @Scheduled(cron = "0 * * * * *")
    public void updateOverdueLoans() {
        List<Loan> loans = loanRepository.findAllActiveExpiredLoans(
                LocalDate.now()
        );

        loans.forEach(loan -> loan.setStatus(LoanStatus.OVERDUE));

        loanRepository.saveAll(loans);
    }

}
