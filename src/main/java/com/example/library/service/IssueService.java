package com.example.library.service;

import com.example.library.dto.IssueRequest;
import com.example.library.exception.BusinessException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Book;
import com.example.library.model.BookIssue;
import com.example.library.model.Member;
import com.example.library.repository.BookIssueRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class IssueService {

    private final BookIssueRepository issueRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final Clock clock;
    private final int maxActiveIssues;
    private final int loanDays;

    public IssueService(BookIssueRepository issueRepository,
                        BookRepository bookRepository,
                        MemberRepository memberRepository,
                        Clock clock,
                        @Value("${library.max-active-issues}") int maxActiveIssues,
                        @Value("${library.loan-days}") int loanDays) {
        this.issueRepository = issueRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.clock = clock;
        this.maxActiveIssues = maxActiveIssues;
        this.loanDays = loanDays;
    }

    @Transactional
    public BookIssue issue(IssueRequest req) {
        Book book = bookRepository.findById(req.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + req.bookId()));
        Member member = memberRepository.findById(req.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + req.memberId()));

        long activeIssues = issueRepository.countByMemberAndReturnedOnIsNull(member);
        if (activeIssues >= maxActiveIssues) {
            throw new BusinessException("Member has reached the active issue limit (" + maxActiveIssues + ")");
        }

        book.checkout();

        LocalDate today = LocalDate.now(clock);
        return issueRepository.save(new BookIssue(book, member, today, today.plusDays(loanDays)));
    }

    @Transactional
    public BookIssue returnBook(Long issueId) {
        BookIssue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found: " + issueId));

        if (issue.isReturned()) {
            throw new BusinessException("This book has already been returned");
        }

        issue.getBook().checkin();
        issue.markReturned(LocalDate.now(clock));
        return issue;
    }

    @Transactional(readOnly = true)
    public List<BookIssue> findAll() {
        return issueRepository.findAll();
    }
}
