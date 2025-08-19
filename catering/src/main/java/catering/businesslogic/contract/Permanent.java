package catering.businesslogic.contract;

import java.time.LocalDate;

public class Permanent implements ContractType {

    private int totalVacationDays = 0;

    public Permanent() {
        
    }

    public Permanent(int totalVacationDays) {
        this.totalVacationDays = totalVacationDays;
    }

    public int getTotalVacationDays() {
        return totalVacationDays;
    }

    public void setTotalVacationDays(int totalVacationDays) {
        this.totalVacationDays = totalVacationDays;
    }

    public float calculateBonus(int percentageExtra, float salary) {
        return salary * (percentageExtra / 100) + (float) (totalVacationDays * 1.5);
    }

    public boolean isExpired(LocalDate contractStartDate, LocalDate contractEndDate) {
        return false;
    }

    public String getType() {
        return "PERMANENT";
    }

}
