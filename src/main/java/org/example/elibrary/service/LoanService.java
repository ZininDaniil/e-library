package org.example.elibrary.service;

import lombok.RequiredArgsConstructor;
import org.example.elibrary.entity.Book;
import org.example.elibrary.entity.Loan;
import org.example.elibrary.entity.Reader;
import org.example.elibrary.exception.BookNotFoundException;
import org.example.elibrary.exception.BusinessConflictException;
import org.example.elibrary.exception.LoanNotFoundException;
import org.example.elibrary.exception.ReaderNotFoundException;
import org.example.elibrary.mapper.LoanMapper;
import org.example.elibrary.model.LoanRequest;
import org.example.elibrary.model.LoanResponse;
import org.example.elibrary.model.LoanStatus;
import org.example.elibrary.repository.BookRepository;
import org.example.elibrary.repository.LoanRepository;
import org.example.elibrary.repository.ReaderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final LoanMapper loanMapper;

    @Transactional
    public LoanResponse loanBook(LoanRequest loanRequest) {

        Book book = bookRepository.findById(loanRequest.bookId()).orElseThrow(
                () -> new BookNotFoundException(loanRequest.bookId()));

        Reader reader = readerRepository.findById(loanRequest.readerId()).orElseThrow(
                () -> new ReaderNotFoundException(loanRequest.readerId()));

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessConflictException("Book with id " + book.getId() + " has no available copies.");
        }

        Loan loan = Loan.builder()
                .book(book)
                .reader(reader)
                .loanDate(LocalDate.now())
                .dueDate(loanRequest.dueDate())
                .status(LoanStatus.ACTIVE)
                .build();

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        return loanMapper.entityToResponse(loanRepository.save(loan));
    }


    @Transactional
    public LoanResponse returnBook(Long id) {
        Loan loan = loanRepository.findById(id).orElseThrow(
                () -> new LoanNotFoundException(id));

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new BusinessConflictException("Loan with id " + id + " has already been returned.");
        }

        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnDate(LocalDate.now());
        return loanMapper.entityToResponse(loanRepository.save(loan));
    }

    public List<LoanResponse> getAllOverdueBooks() {
        return loanRepository.findAllByStatus(LoanStatus.OVERDUE)
                .stream()
                .map(loanMapper::entityToResponse)
                .toList();
    }

    public List<LoanResponse> getReaderHistory(Long readerId) {
        return loanRepository.findAllByReaderId(readerId)
                .stream()
                .map(loanMapper::entityToResponse)
                .toList();
    }
}
