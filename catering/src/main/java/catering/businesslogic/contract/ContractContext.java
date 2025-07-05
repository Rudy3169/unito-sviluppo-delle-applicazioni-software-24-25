package catering.businesslogic.contract;

import java.time.LocalDate;

// poi vedere attributi contract (salary = formula) tanto vale caricare solo dati formula
// tutti i metodi per calcolarsi attributi falli qua sfruttando ContractType e quelli che implementano
// in manager metodi CRUD + db tramite persistence

public class ContractContext { 

    private int id;

    private LocalDate contractStartDate;

    private LocalDate contractEndDate;

    private float hourlyPay;

    private int workingHours;

    private String type;

    private int holidayBonusPercentage = 0; 

    private int totalVacationDays = 0;

    private ContractType contractType;

    public ContractContext(LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay, 
    int workingHours, ContractType contractType) {
        this.contractStartDate = contractStartDate;
        this.contractEndDate = contractEndDate;
        this.hourlyPay = hourlyPay;
        this.workingHours = workingHours;
        this.contractType = contractType;
        type = getType();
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

    public LocalDate getContractEndDate() {
        return contractEndDate;
    }

    public void setContractEndDate(LocalDate contractEndDate) {
        this.contractEndDate = contractEndDate;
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

    public int getHolidayBonusPercentage() {
        return holidayBonusPercentage;
    }

    public void setHolidayBonusPercentage(int holidayBonusPercentage) {
        this.holidayBonusPercentage = holidayBonusPercentage;
    }

    public int getTotalVacationDays() {
        return totalVacationDays;
    }

    public void setTotalVacationDays(int totalVacationDays) {
        this.totalVacationDays = totalVacationDays;
    }

    public String getType() {
        return contractType.getType();
    }

    public float calculateSalary() {
        return contractType.calculateSalary(hourlyPay, workingHours, holidayBonusPercentage);
    }

    public boolean isExpired() {
        return contractType.isExpired(contractStartDate, contractEndDate);
    }

    /* 
    public void changeContractType() {
        switch (contractType.getContractType()) {
            case PERMANENT -> contractType = new Occasional();
            case OCCASIONAL -> contractType = new Permanent();
        }
    }
    */

}