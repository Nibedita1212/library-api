package com.example.library.dto;

import com.example.library.model.BookIssue;

import java.time.LocalDate;

public record IssueResponse(
        Long id,
        Long bookId,
        String bookTitle,
        Long memberId,
        String memberName,
        LocalDate issuedOn,
        LocalDate dueOn,
        LocalDate returnedOn
) {
    public static IssueResponse from(BookIssue issue) {
        return new IssueResponse(
                issue.getId(),
                issue.getBook().getId(),
                issue.getBook().getTitle(),
                issue.getMember().getId(),
                issue.getMember().getName(),
                issue.getIssuedOn(),
                issue.getDueOn(),
                issue.getReturnedOn()
        );
    }
}
