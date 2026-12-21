package com.example.library.service;

import com.example.library.dto.IssueRequest;
import com.example.library.exception.BusinessException;
import com.example.library.model.Book;
import com.example.library.model.BookIssue;
import com.example.library.model.Member;
import com.example.library.repository.BookIssueRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    @Mock private BookIssueRepository issueRepository;
    @Mock private BookRepository bookRepository;
    @Mock private MemberRepository memberRepository;

    private IssueService issueService;

    @BeforeEach
    void setUp() {
        // 2026-12-19 10:00 IST
        Clock clock = Clock.fixed(Instant.parse("2026-12-19T04:30:00Z"), IST);
        issueService = new IssueService(issueRepository, bookRepository, memberRepository, clock, 3, 14);
    }

    @Test
    void issue_success_decrementsCopiesAndSetsDueDate() {
        Book book = new Book("Dune", "Frank Herbert", "111", 2);
        Member member = new Member("Asha", "asha@example.com");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(member));
        when(issueRepository.countByMemberAndReturnedOnIsNull(member)).thenReturn(0L);
        when(issueRepository.save(any(BookIssue.class))).thenAnswer(inv -> inv.getArgument(0));

        BookIssue issue = issueService.issue(new IssueRequest(1L, 2L));

        assertEquals(1, book.getAvailableCopies());
        assertEquals(LocalDate.of(2026, 12, 19), issue.getIssuedOn());
        assertEquals(LocalDate.of(2027, 1, 2), issue.getDueOn());
    }

    @Test
    void issue_nearMidnightInIndia_usesIstDateNotUtc() {
        // 2026-12-18 20:00 UTC is already 2026-12-19 01:30 IST
        Clock lateNight = Clock.fixed(Instant.parse("2026-12-18T20:00:00Z"), IST);
        IssueService service = new IssueService(issueRepository, bookRepository, memberRepository, lateNight, 3, 14);

        Book book = new Book("Dune", "Frank Herbert", "111", 2);
        Member member = new Member("Asha", "asha@example.com");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(member));
        when(issueRepository.countByMemberAndReturnedOnIsNull(member)).thenReturn(0L);
        when(issueRepository.save(any(BookIssue.class))).thenAnswer(inv -> inv.getArgument(0));

        BookIssue issue = service.issue(new IssueRequest(1L, 2L));

        assertEquals(LocalDate.of(2026, 12, 19), issue.getIssuedOn());
    }

    @Test
    void issue_noCopiesLeft_throws() {
        Book book = new Book("Dune", "Frank Herbert", "111", 1);
        book.checkout();
        Member member = new Member("Asha", "asha@example.com");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(member));
        when(issueRepository.countByMemberAndReturnedOnIsNull(member)).thenReturn(0L);

        assertThrows(BusinessException.class, () -> issueService.issue(new IssueRequest(1L, 2L)));
        verify(issueRepository, never()).save(any());
    }

    @Test
    void issue_memberLimitReached_throws() {
        Book book = new Book("Dune", "Frank Herbert", "111", 5);
        Member member = new Member("Asha", "asha@example.com");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(member));
        when(issueRepository.countByMemberAndReturnedOnIsNull(member)).thenReturn(3L);

        assertThrows(BusinessException.class, () -> issueService.issue(new IssueRequest(1L, 2L)));
        assertEquals(5, book.getAvailableCopies());
    }

    @Test
    void returnBook_success_incrementsCopiesAndSetsReturnDate() {
        Book book = new Book("Dune", "Frank Herbert", "111", 2);
        book.checkout();
        Member member = new Member("Asha", "asha@example.com");
        BookIssue issue = new BookIssue(book, member, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15));
        when(issueRepository.findById(10L)).thenReturn(Optional.of(issue));

        BookIssue result = issueService.returnBook(10L);

        assertTrue(result.isReturned());
        assertEquals(LocalDate.of(2026, 12, 19), result.getReturnedOn());
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    void returnBook_alreadyReturned_throws() {
        Book book = new Book("Dune", "Frank Herbert", "111", 2);
        BookIssue issue = new BookIssue(book, new Member("Asha", "a@x.com"), LocalDate.now(), LocalDate.now());
        issue.markReturned(LocalDate.now());
        when(issueRepository.findById(10L)).thenReturn(Optional.of(issue));

        assertThrows(BusinessException.class, () -> issueService.returnBook(10L));
    }
}
