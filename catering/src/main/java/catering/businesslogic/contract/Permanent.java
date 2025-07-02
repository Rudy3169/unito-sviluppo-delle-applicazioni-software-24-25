package catering.businesslogic.contract;

import java.time.LocalDate;

import catering.businesslogic.vacation.Vacation;
import catering.businesslogic.contract.ContractContext.Type;

public class Permanent implements ContractType {

    private int holidayBonusPercentage; 

    private Vacation vacation;

    public float calculateSalary(float hourlyPay, int workingHours) {
        float baseSalary = hourlyPay * workingHours;
        return baseSalary + baseSalary * (holidayBonusPercentage / 100);
    }

    public boolean isContractExpired(LocalDate currentDate, LocalDate contractEndDate) {
        return false;
    }

    public boolean hasVacation(Vacation vacation) {
        return vacation != null;
    }

    public Type getContractType() {
        return Type.PERMANENT;
    }

}
