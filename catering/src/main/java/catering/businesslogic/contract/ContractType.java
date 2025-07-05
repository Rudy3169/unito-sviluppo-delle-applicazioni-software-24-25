package catering.businesslogic.contract;

import java.time.LocalDate;

public interface ContractType {

    public float calculateSalary(float hourlyPay, int workingHours, int holidayBonusPercentage);

    public boolean isExpired(LocalDate contractStartDate, LocalDate contractEndDate);

    public String getType();

}
