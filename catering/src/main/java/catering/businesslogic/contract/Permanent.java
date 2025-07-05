package catering.businesslogic.contract;

import java.time.LocalDate;

public class Permanent implements ContractType {

    public Permanent() {
        
    }

    public float calculateSalary(float hourlyPay, int workingHours, int holidayBonusPercentage) {
        float baseSalary = hourlyPay * workingHours;
        return baseSalary + baseSalary * (holidayBonusPercentage / 100);
    }

    public boolean isExpired(LocalDate contractStartDate, LocalDate contractEndDate) {
        return false;
    }

    public String getType() {
        return "PERMANENT";
    }

}
