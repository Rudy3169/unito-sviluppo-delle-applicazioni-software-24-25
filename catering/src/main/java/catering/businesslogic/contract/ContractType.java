package catering.businesslogic.contract;

import java.time.LocalDate;

public interface ContractType {

    public float calculateBonus(int percentageExtra, float salary);

    public boolean isExpired(LocalDate contractStartDate, LocalDate contractEndDate);

    public String getType();

}
