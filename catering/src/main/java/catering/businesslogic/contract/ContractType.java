package catering.businesslogic.contract;

import catering.businesslogic.contract.ContractContext.Type;

public interface ContractType {

    public float calculateSalary(float hourlyPay, int workingHours);

    public Type getContractType();

}
