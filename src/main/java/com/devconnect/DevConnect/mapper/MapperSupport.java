package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.exception.InvalidRequestException;

/** Small helpers shared by the mappers for PUT/PATCH field handling. */
final class MapperSupport {

    private MapperSupport() {}

    static String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** PATCH rule for a required text field: null = unchanged, blank = 400, otherwise trimmed value. */
    static String patchRequired(String incoming, String current, String fieldName) {
        if (incoming == null) {
            return current;
        }
        String trimmed = incoming.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidRequestException(fieldName + " must not be blank");
        }
        return trimmed;
    }

    /** PATCH rule for an optional text field: null = unchanged, blank = clear (null), otherwise trimmed value. */
    static String patchOptional(String incoming, String current) {
        if (incoming == null) {
            return current;
        }
        return trimOrNull(incoming);
    }
}
