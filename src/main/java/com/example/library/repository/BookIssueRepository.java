package com.example.library.repository;

import com.example.library.model.BookIssue;
import com.example.library.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookIssueRepository extends JpaRepository<BookIssue, Long> {
    long countByMemberAndReturnedOnIsNull(Member member);
}
