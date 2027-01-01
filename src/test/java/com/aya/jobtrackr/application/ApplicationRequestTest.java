package com.aya.jobtrackr.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class ApplicationRequestTest {
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void rejectsBlankCompany(String company) {
        ApplicationRequest request = new ApplicationRequest(company, "QA", Status.APPLIED, null, null);
        assertThrows(IllegalArgumentException.class, request::toApplication);
    }

    @Test
    void acceptsMaximumLengthsAndStripsSpaces() {
        ApplicationRequest request = new ApplicationRequest("  CGI ", "a".repeat(255),
                Status.OA, null, "n".repeat(2000));
        Application application = request.toApplication();
        assertEquals("CGI", application.getCompanyName());
        assertEquals(255, application.getRoleTitle().length());
        assertEquals(2000, application.getNotes().length());
        assertNull(application.getId());
    }

    @Test
    void rejectsTooLongTitle() {
        assertThrows(IllegalArgumentException.class, () ->
                new ApplicationRequest("CGI", "a".repeat(256), Status.OA, null, null).toApplication());
    }

    @Test
    void rejectsTooLongNotes() {
        assertThrows(IllegalArgumentException.class, () ->
                new ApplicationRequest("CGI", "QA", Status.OA, null, "n".repeat(2001)).toApplication());
    }

    @Test
    void requiresStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                new ApplicationRequest("CGI", "QA", null, null, null).toApplication());
    }
}
