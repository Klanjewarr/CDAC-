package com.cdac.harness.module4_rest;

/**
 * Request payload for creating or updating a Book via REST API.
 */
public record CreateBookRequest(
        String title,
        String isbn,
        String authorName
) {}
