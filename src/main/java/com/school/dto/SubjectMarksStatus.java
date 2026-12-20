package com.school.dto;

import com.school.entity.Subject;

/** Marks-entry progress of one subject of an exam. */
public class SubjectMarksStatus {

    private final Subject subject;
    private final long entered;
    private final long total;

    public SubjectMarksStatus(Subject subject, long entered, long total) {
        this.subject = subject;
        this.entered = entered;
        this.total = total;
    }

    public Subject getSubject() {
        return subject;
    }

    public long getEntered() {
        return entered;
    }

    public long getTotal() {
        return total;
    }

    public boolean isComplete() {
        return total > 0 && entered >= total;
    }
}
