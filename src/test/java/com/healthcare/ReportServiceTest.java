
package com.healthcare;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.healthcare.service.ReportService;

class ReportServiceTest {

    @Test
    void cancellationRateCorrect() {

        assertEquals(
                25.0,
                ReportService.cancellationRate(1, 4),
                0.001
        );
    }

    @Test
    void zeroTotalGivesZero() {

        assertEquals(
                0.0,
                ReportService.cancellationRate(0, 0),
                0.001
        );
    }
}

