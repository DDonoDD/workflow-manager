package it.workflowmanager.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import it.workflowmanager.integration.holidays.HolidayResponse;
import it.workflowmanager.integration.holidays.NagerDateClient;

@Service
public class HolidayService {

    private final NagerDateClient nagerDateClient;

    public HolidayService(NagerDateClient nagerDateClient) {
        this.nagerDateClient = nagerDateClient;
    }

    public HolidayResponse[] getItalianPublicHolidays(int year) {

        if (year < 2020 || year > 2100) {
            throw new IllegalArgumentException(
                    "Anno non valido. Inserire un anno compreso tra 2020 e 2100."
            );
        }

        return nagerDateClient.getPublicHolidays(year, "IT");
    }

    public LocalDate calculateDeliveryDate(
            LocalDate startDate,
            int workingDays) {

        if (startDate == null) {
            throw new IllegalArgumentException(
                    "La data iniziale è obbligatoria."
            );
        }

        if (workingDays < 1 || workingDays > 365) {
            throw new IllegalArgumentException(
                    "I giorni lavorativi devono essere compresi tra 1 e 365."
            );
        }

        Map<Integer, Set<LocalDate>> holidaysByYear = new HashMap<>();

        LocalDate deliveryDate = startDate;
        int calculatedDays = 0;

        while (calculatedDays < workingDays) {

            deliveryDate = deliveryDate.plusDays(1);

            if (deliveryDate.getDayOfWeek().getValue() >= 6) {
                continue;
            }

            int year = deliveryDate.getYear();

            Set<LocalDate> holidays = holidaysByYear.computeIfAbsent(
                    year,
                    y -> {
                        HolidayResponse[] response =
                                getItalianPublicHolidays(y);

                        Set<LocalDate> dates = new HashSet<>();

                        for (HolidayResponse holiday : response) {
                            if (holiday.nationalHoliday()) {
                                dates.add(LocalDate.parse(holiday.date()));
                            }
                        }

                        return dates;
                    }
            );

            if (!holidays.contains(deliveryDate)) {
                calculatedDays++;
            }
        }

        return deliveryDate;
    }
}