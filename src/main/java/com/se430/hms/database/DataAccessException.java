package com.se430.hms.database;

import com.se430.hms.util.HospitalException;

/** Wraps a technical database failure so that callers never handle {@code SQLException}. */
public class DataAccessException extends HospitalException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
