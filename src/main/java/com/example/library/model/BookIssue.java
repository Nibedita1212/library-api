package com.example.library.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "book_issues")
public class BookIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "book_id")
    private Book book;

    @ManyToOne(optional = false)
    @JoinColumn(name = "member_id")
    private Member member;

    private LocalDate issuedOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;

    protected BookIssue() {
    }

    public BookIssue(Book book, Member member, LocalDate issuedOn, LocalDate dueOn) {
        this.book = book;
        this.member = member;
        this.issuedOn = issuedOn;
        this.dueOn = dueOn;
    }

    public boolean isReturned() {
        return returnedOn != null;
    }

    public void markReturned(LocalDate date) {
        this.returnedOn = date;
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getIssuedOn() { return issuedOn; }
    public LocalDate getDueOn() { return dueOn; }
    public LocalDate getReturnedOn() { return returnedOn; }
}
