package it.workflowmanager.controller;

import java.time.LocalDate;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.workflowmanager.integration.holidays.HolidayResponse;
import it.workflowmanager.service.HolidayService;

@RestController
@RequestMapping("/api/holidays")
public class HolidayController {

    private final HolidayService holidayService;

    public HolidayController(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    @GetMapping("/italy/{year}")
    public HolidayResponse[] getItalianPublicHolidays(
            @PathVariable int year) {

        return holidayService.getItalianPublicHolidays(year);
    }

    @GetMapping("/calculate-delivery")
    public LocalDate calculateDeliveryDate(
            @RequestParam LocalDate startDate,
            @RequestParam int workingDays) {

        return holidayService.calculateDeliveryDate(
                startDate,
                workingDays
        );
    }
}