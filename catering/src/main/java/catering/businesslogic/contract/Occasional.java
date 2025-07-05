package catering.businesslogic.contract;

import java.time.LocalDate;

public class Occasional implements ContractType {

    public Occasional() {

    }

    public float calculateSalary(float hourlyPay, int workingHours, int holidayBonusPercentage) {
        return hourlyPay * workingHours;
    }

    public boolean isExpired(LocalDate contractStartDate, LocalDate contractEndDate) {
        return contractStartDate.isAfter(contractEndDate);
    }

    public String getType() {
        return "OCCASIONAL";
    }

}
