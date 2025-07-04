package catering.businesslogic.contract;

public class Permanent implements ContractType {

    private int idContract;

    private int holidayBonusPercentage; 

    private int totalVacationDays = 0;

    private Integer idVacation = null;

    public Permanent(int holidayBonusPercentage) {
        this.holidayBonusPercentage = holidayBonusPercentage;
    }

    public Permanent() {
        
    }

    public int getIdContract() {
        return idContract;
    }

    public int getHolidayBonusPercentage() {
        return holidayBonusPercentage;
    }

    public void setHolidayBonusPercentage(int holidayBonusPercentage) {
        this.holidayBonusPercentage = holidayBonusPercentage;
    }

    public int getTotalVacationDays() {
        return totalVacationDays;
    }

    public void setTotalVacationDays(int totalVacationDays) {
        this.totalVacationDays = totalVacationDays;
    }

    public int getIdVacation() {
        return idVacation;
    }

    public void setIdVacation(int idVacation) {
        this.idVacation = idVacation;
    }

    public float calculateSalary(float hourlyPay, int workingHours) {
        float baseSalary = hourlyPay * workingHours;
        return baseSalary + baseSalary * (holidayBonusPercentage / 100);
    }

    public boolean hasVacation(Integer idVacation) {
        return idVacation != null;
    }

}
