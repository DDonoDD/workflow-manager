package it.workflowmanager.integration.holidays;

public record HolidayResponse(
        String date,
        String name,
        String countryCode,
        boolean nationalHoliday,
        String[] subdivisionCodes,
        String[] holidayTypes
) {
}