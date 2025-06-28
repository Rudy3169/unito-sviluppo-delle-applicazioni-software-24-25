package catering.businesslogic.staff;

import catering.businesslogic.contract.ContractContext;

public interface StaffFactory {

    public StaffMember createStaffMember(StaffMember staffMember);

    public StaffMember getStaffMember(); // se viene preso dal DB ok, se restituisce oggetto allora metodo va dentro StaffMember

    public StaffMember modifyStaffMember(StaffMember staffMember); // vedere se farlo per ogni singolo attributo

    public void deleteStaffMember(StaffMember staffMember);

    public void addContract(ContractContext contract);

    public void removeContract();

}
