package catering.businesslogic.vacation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Vacation {

    private int id;

    private LocalDate vacationStartDate;

    private LocalDate vacationEndDate;

    private int vacationDays;

    private String state;

    private int idContract;

    public Vacation(LocalDate vacationStartDate, LocalDate vacationEndDate, int idContract) {
        this.vacationStartDate = vacationStartDate;
        this.vacationEndDate = vacationEndDate;
        vacationDays = calculateVacationDays();
        this.idContract = idContract;
    }

    public Vacation(int id, LocalDate vacationStartDate, LocalDate vacationEndDate, String state, int idContract) {
        this.id = id;
        this.vacationStartDate = vacationStartDate;
        this.vacationEndDate = vacationEndDate;
        vacationDays = calculateVacationDays();
        this.state = state;
        this.idContract = idContract;
    }

    private int calculateVacationDays() {
        long daysBetween = ChronoUnit.DAYS.between(vacationStartDate, vacationEndDate);
        return (int) daysBetween + 1;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public int getIdContract() {
        return idContract;
    }

    //TODO:gestire ancora gli stati forse

}
