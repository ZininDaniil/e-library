package org.example.elibrary.repository;

import org.example.elibrary.entity.Loan;
import org.example.elibrary.model.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findAllByStatus(LoanStatus status);

    List<Loan> findAllByReaderId(Long readerId);

    @Query("SELECT l from Loan l WHERE l.status = 'ACTIVE' AND l.dueDate < :now")
    List<Loan> findAllActiveExpiredLoans(LocalDate now);
}
