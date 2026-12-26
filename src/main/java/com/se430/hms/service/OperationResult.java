package com.se430.hms.service;

/** What a successful operation produced, together with the confirmation shown to the user. */
public record OperationResult<T>(T value, String message) {
}
