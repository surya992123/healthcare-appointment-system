package com.healthcare.service;
public class ReportTest {
    public static void main(String[] args) {

        ReportService report = new ReportService();

        System.out.println(report.generateSummary());

        // Test pure function
        System.out.println(
                "Test cancellation rate: " +
                        ReportService.cancellationRate(2, 10) + "%"
        );
    }
}
