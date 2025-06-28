package catering.businesslogic.vacation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Vacation {

    private LocalDate vacationStartDate;

    private LocalDate vacationEndDate;

    private int vacationDays;

    public Vacation(LocalDate vacationStartDate, LocalDate vacationEndDate) {
        this.vacationStartDate = vacationStartDate;
        this.vacationEndDate = vacationEndDate;
        vacationDays = calculateVacationDays();
    }

    private int calculateVacationDays() {
        long daysBetween = ChronoUnit.DAYS.between(vacationStartDate, vacationEndDate);
        return (int) daysBetween + 1;
    }

    public LocalDate getVacationStartDate() {
        return this.vacationStartDate;
    }

    public void setVacationStartDate(LocalDate vacationStartDate) {
        this.vacationStartDate = vacationStartDate;
    }

    public LocalDate getVacationEndDate() {
        return this.vacationEndDate;
    }

    public void setVacationEndDate(LocalDate vacationEndDate) {
        this.vacationEndDate = vacationEndDate;
    }

    public int getVacationDays() {
        return this.vacationDays;
    }

}
