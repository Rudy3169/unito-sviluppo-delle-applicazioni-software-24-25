package catering.businesslogic.contract;

import java.time.LocalDate;
import catering.businesslogic.contract.ContractContext.Type;

public class Occasional implements ContractType {

    private LocalDate contractEndDate;

    public float calculateSalary(float hourlyPay, int workingHours) {
        return hourlyPay * workingHours;
    }

    public Type getContractType() {
        return Type.OCCASIONAL;
    }

    public boolean isContractExpired() {
        return con
    }

}
