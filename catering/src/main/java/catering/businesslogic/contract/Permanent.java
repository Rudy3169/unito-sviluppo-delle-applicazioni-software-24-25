package catering.businesslogic.contract;

import java.time.LocalDate;

import catering.businesslogic.vacation.Vacation;

public class Permanent implements ContractType{

    public float calculateSalary(float hourlyPay, int workingHours, int holidayBonusPercentage) {
        float baseSalary = hourlyPay * workingHours;
        return baseSalary + baseSalary * (holidayBonusPercentage / 100);
    }

    public boolean isContractExpired(LocalDate currentDate, LocalDate contractEndDate) {
        return false;
    }

    public boolean hasVacation(Vacation vacation) {
        return vacation != null;
    }

    public String getTypeContract() {
        return "Permanent";
    }

}
