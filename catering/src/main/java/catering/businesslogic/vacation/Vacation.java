package catering.businesslogic.vacation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Vacation {

    private LocalDate startDate;

    private LocalDate endDate;

    private int vacationDays;

    public Vacation(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
        vacationDays = calculateVacationDays();
    }

    private int calculateVacationDays() {
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
        return (int) daysBetween + 1;
    }

    public LocalDate getStartDate() {
        return this.startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return this.endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public int getVacationDays() {
        return this.vacationDays;
    }

}
