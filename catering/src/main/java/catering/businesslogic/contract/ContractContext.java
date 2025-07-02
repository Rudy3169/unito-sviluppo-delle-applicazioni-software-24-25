package catering.businesslogic.contract;

import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException; 

// TODO: togliere prima days dal db vacations, dato ridondante calcolabile, 
// poi vedere attributi contract (salary = formula) tanto vale caricare solo dati formula
// tutti i metodi per calcolarsi attributi falli qua sfruttando ContractType e quelli che implementano
// in manager metodi CRUD + db tramite persistence

public class ContractContext { 

    private int id;

    private LocalDate contractStartDate;

    private float hourlyPay;

    private int workingHours; 

    public enum Type {
        PERMANENT,
        OCCASIONAL
    }

    public ContractContext(LocalDate contractStartDate, float hourlyPay,
                    int workingHours) {
        this.contractStartDate = contractStartDate;
        this.hourlyPay = hourlyPay;
        this.workingHours = workingHours;
    }

    public int getId() {
        return id;
    }

    public LocalDate getContractStartDate() {
        return contractStartDate;
    }

    public void setContractStartDate(LocalDate contractStartDate) {
        this.contractStartDate = contractStartDate;
    }

    public float getHourlyPay() {
        return hourlyPay;
    }

    public void setHourlyPay(float hourlyPay) {
        this.hourlyPay = hourlyPay;
    }

    public int getWorkingHours() {
        return workingHours;
    }

    public void setWorkingHours(int workingHours) {
        this.workingHours = workingHours;
    }

    public float calculateSalary() {
        return currentContract.calculateSalary(hourlyPay, workingHours);
    }

    // TODO: gestire eccezione
    public void changeContractType(ContractType newType) throws UseCaseLogicException {
        if (currentContract.getContractType() == newType.getContractType()) {
            throw new UseCaseLogicException("Il contratto è già di questo tipo.");
        }
        switch (newType.getContractType()) {
            case PERMANENT -> currentContract = new Permanent();
            case OCCASIONAL -> currentContract = new Occasional();
        }
    }

}