package catering.businesslogic.contract;

import java.time.LocalDate;

public class Occasional implements ContractType {

    public Occasional() {

    }

    public float calculateBonus(int percentageExtra, float salary) {
        return salary * (percentageExtra / 100);
    }

    public boolean isExpired(LocalDate contractStartDate, LocalDate contractEndDate) {
        return contractStartDate.isAfter(contractEndDate);
    }

    public String getType() {
        return "OCCASIONAL";
    }

}
