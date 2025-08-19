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

    private float bonus = 0;

    private int idStaffMember;

    private ContractType contractType;

    public ContractContext(LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay, 
    int workingHours, ContractType contractType, int idStaffMember) {
        this.contractStartDate = contractStartDate;
        this.contractEndDate = contractEndDate;
        this.hourlyPay = hourlyPay;
        this.workingHours = workingHours;
        this.contractType = contractType;
        this.idStaffMember = idStaffMember;
    }

    public ContractContext(int id, LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay, 
    int workingHours, float bonus, ContractType contractType, int idStaffMember) {
        this.id = id;
        this.contractStartDate = contractStartDate;
        this.contractEndDate = contractEndDate;
        this.hourlyPay = hourlyPay;
        this.workingHours = workingHours;
        this.bonus = bonus;
        this.contractType = contractType;
        this.idStaffMember = idStaffMember;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public float getBonus() {
        return bonus;
    }

    public ContractType getContractType() {
        return contractType;
    }

    public void setContractType(ContractType contractType) {
        this.contractType = contractType;
    }

    public int getIdStaffMember() {
        return idStaffMember;
    }

    public float calculateSalary() {
        return hourlyPay * workingHours + bonus;
    }

    public void calculateBonus(int percentageExtra, float salary) {
        bonus = contractType.calculateBonus(percentageExtra, salary);
    }

    public boolean isExpired() {
        return contractType.isExpired(contractStartDate, contractEndDate);
    }

    public String getType() {
        return contractType.getType();
    }

    // metodi non richiesti, ma citati per motivare pattern strategy

    // calculateTFR()
    // getNoticePeriodDays()
    // canBeRenewed()

}