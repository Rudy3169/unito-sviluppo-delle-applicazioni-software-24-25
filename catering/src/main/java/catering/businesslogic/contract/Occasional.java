package catering.businesslogic.contract;

import java.time.LocalDate;

public class Occasional implements ContractType {

    private LocalDate contractEndDate;

    public Occasional() {

    }

    public void setContractEndDate(LocalDate contractEndDate) {
        this.contractEndDate = contractEndDate;
    }

    public LocalDate getContractEndDate() {
        return contractEndDate;
    }

    public float calculateSalary(float hourlyPay, int workingHours) {
        return hourlyPay * workingHours;
    }

    public boolean isContractExpired(LocalDate contractStartDate, LocalDate contractEndDate) {
        return contractStartDate.isAfter(contractEndDate);
    }

}
