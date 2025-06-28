package catering.businesslogic.contract;

import java.time.LocalDate;

import catering.businesslogic.vacation.Vacation;

public interface ContractType {

    public float calculateSalary(float hourlyPay, int workingHours, int holidayBonusPercentage);

    public boolean isContractExpired(LocalDate currentDate, LocalDate contractEndDate); 

    public boolean hasVacation(Vacation vacation);

    public String getTypeContract(); 

}
