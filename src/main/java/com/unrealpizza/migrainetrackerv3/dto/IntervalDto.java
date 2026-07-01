package com.unrealpizza.migrainetrackerv3.dto;

import java.time.LocalDate;

public record IntervalDto(
        LocalDate start,
        LocalDate end
) {
}
