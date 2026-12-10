package com.douglasgd.peoplemanagement.employee.domain.valueobject;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A normalized, valid email address for an employee.
 */
public record EmailAddress(String value) {

    private static final int MAX_LENGTH = 254;
    private static final int MAX_LOCAL_PART_LENGTH = 64;
    private static final Pattern LOCAL_PART_PATTERN = Pattern.compile(
            "[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*");
    private static final Pattern DOMAIN_LABEL_PATTERN = Pattern.compile(
            "[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?");

    public EmailAddress {
        value = normalize(value);
        validate(value);
    }

    private static String normalize(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Email address must be provided.");
        }
        return value.strip().toLowerCase(Locale.ROOT);
    }

    private static void validate(String value) {
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Email address must not be empty.");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Email address must not exceed 254 characters.");
        }

        String[] parts = value.split("@", -1);
        if (parts.length != 2 || !isValidLocalPart(parts[0]) || !isValidDomain(parts[1])) {
            throw new IllegalArgumentException("Email address must have a valid format.");
        }
    }

    private static boolean isValidLocalPart(String localPart) {
        return !localPart.isEmpty()
                && localPart.length() <= MAX_LOCAL_PART_LENGTH
                && LOCAL_PART_PATTERN.matcher(localPart).matches();
    }

    private static boolean isValidDomain(String domain) {
        String[] labels = domain.split("\\.", -1);
        if (labels.length < 2) {
            return false;
        }

        for (String label : labels) {
            if (!DOMAIN_LABEL_PATTERN.matcher(label).matches()) {
                return false;
            }
        }
        return true;
    }
}
