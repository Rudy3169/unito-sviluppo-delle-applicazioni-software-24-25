package catering.businesslogic.contract;

import java.time.LocalDate;

import catering.businesslogic.vacation.Vacation;

public class Occasional implements ContractType{

    public float calculateSalary(float hourlyPay, int workingHours, int holidayBonusPercentage) {
        return hourlyPay * workingHours;
    }

    public boolean isContractExpired(LocalDate currentDate, LocalDate contractEndDate) {
        return currentDate.isBefore(contractEndDate);
    }

    public boolean hasVacation(Vacation vacation) {
        return false;
    }

    public String getTypeContract() {
        return "Occasional";
    }

}
