package catering.businesslogic.vacation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// TODO: vedere se togliere days dal db vacations, dato ridondante calcolabile
public class Vacation {

    private int id;

    private LocalDate vacationStartDate;

    private LocalDate vacationEndDate;

    private int vacationDays;

    private int idContract;

    public Vacation(LocalDate vacationStartDate, LocalDate vacationEndDate, int idContract) {
        this.vacationStartDate = vacationStartDate;
        this.vacationEndDate = vacationEndDate;
        vacationDays = calculateVacationDays();
        this.idContract = idContract;
    }

    public Vacation(int id, LocalDate vacationStartDate, LocalDate vacationEndDate) {
        this.id = id;
        this.vacationStartDate = vacationStartDate;
        this.vacationEndDate = vacationEndDate;
        vacationDays = calculateVacationDays();
    }

    public Vacation(int id, LocalDate vacationStartDate, LocalDate vacationEndDate, int vacationDays, int idContract) {
        this.vacationStartDate = vacationStartDate;
        this.vacationEndDate = vacationEndDate;
        this.vacationDays = vacationDays;
    }

    private int calculateVacationDays() {
        long daysBetween = ChronoUnit.DAYS.between(vacationStartDate, vacationEndDate);
        return (int) daysBetween + 1;
    }

    public int getId() {
        return this.id;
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

    public void setVacationDays(LocalDate vacationStartDate, LocalDate vacationEndDate) {
        long daysBetween = ChronoUnit.DAYS.between(vacationStartDate, vacationEndDate);
        vacationDays = (int) daysBetween + 1;
    }

    public int getIdContract() {
        return idContract;
    }

}
