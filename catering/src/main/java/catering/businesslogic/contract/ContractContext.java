package catering.businesslogic.contract;

import java.time.LocalDate;

import catering.businesslogic.vacation.Vacation; 

public class ContractContext { 

    private LocalDate contractStartDate;

    private LocalDate contractEndDate;

    private float hourlyPay;

    private int workingHours;

    private int holidayBonusPercentage; 

    private Vacation vacation; 

    private ContractType currentContractType; 

    public ContractContext(LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay,
                    int workingHours, int holidayBonusPercentage, ContractType initialType) {
        this.contractStartDate = contractStartDate;
        this.contractEndDate = contractEndDate;
        this.hourlyPay = hourlyPay;
        this.workingHours = workingHours;
        this.holidayBonusPercentage = holidayBonusPercentage;
        this.currentContractType = initialType; 
    }

    public void changeContractType(ContractType newType) {
        if (this.currentContractType.getClass() == newType.getClass()) {
             System.out.println("Il contratto è già di questo tipo. Nessun cambiamento necessario.");
             return;
        }
        this.currentContractType = newType;
        if (newType instanceof Permanent) {
            this.contractEndDate = null;
        }
        // aggiungere controlli
    }

    public float calculateSalary() {
        return currentContractType.calculateSalary(hourlyPay, workingHours, holidayBonusPercentage);
    }

    public boolean isExpired() {
        return currentContractType.isContractExpired(contractStartDate, contractEndDate);
    }

    public boolean hasVacation() {
        return currentContractType.hasVacation(vacation);
    }

}