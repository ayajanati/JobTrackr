package com.aya.jobtrackr.application;

import java.time.LocalDate;

public record ApplicationRequest(
        String companyName,
        String roleTitle,
        Status status,
        LocalDate appliedDate,
        String notes) {

    public Application toApplication() {
        String company = requiredText(companyName, "Entreprise");
        String title = requiredText(roleTitle, "Poste");
        if (status == null) {
            throw new IllegalArgumentException("Choisissez un statut.");
        }

        String comment = notes == null ? "" : notes.strip();
        if (comment.length() > Application.MAX_NOTES_LENGTH) {
            throw new IllegalArgumentException("Notes limitées à 2 000 caractères.");
        }
        return new Application(null, company, title, status, appliedDate, comment);
    }

    private static String requiredText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " obligatoire.");
        }
        String text = value.strip();
        if (text.length() > 255) {
            throw new IllegalArgumentException(field + " limité à 255 caractères.");
        }
        return text;
    }
}
