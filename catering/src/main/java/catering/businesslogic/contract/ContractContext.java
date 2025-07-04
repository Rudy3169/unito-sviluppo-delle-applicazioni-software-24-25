package catering.businesslogic.contract;

import java.time.LocalDate;

// poi vedere attributi contract (salary = formula) tanto vale caricare solo dati formula
// tutti i metodi per calcolarsi attributi falli qua sfruttando ContractType e quelli che implementano
// in manager metodi CRUD + db tramite persistence

public class ContractContext { 

    private int id;

    private LocalDate contractStartDate;

    private float hourlyPay;

    private int workingHours; 

    private String type;

    private ContractType contractType;

    public ContractContext(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours, String type, ContractType contractType) {
        this.contractStartDate = contractStartDate;
        this.hourlyPay = hourlyPay;
        this.workingHours = workingHours;
        this.type = type;
        this.contractType = contractType;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public ContractType getContractType() {
        return contractType;
    }

    public void setWorkingHours(int workingHours) {
        this.workingHours = workingHours;
    }

    public float calculateSalary() {
        return contractType.calculateSalary(hourlyPay, workingHours);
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