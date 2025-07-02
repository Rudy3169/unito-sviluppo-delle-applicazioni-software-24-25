package catering.businesslogic.staff;

import catering.businesslogic.contract.ContractContext;

public class BaseStaffMember implements StaffMember{

    // contiene tutti gli attributi comuni
    // sviluppa tutti i metodi comuni tra organizzatore, cuoco, chef e personale servizio

    private int id;

    private String name;

    private String phoneNumber;

    private String email;

    private String address;

    private String taxIdCode;

    private ContractContext contract;

    public String getName() {
        return name;
    }

    public boolean hasContract() {
        return contract != null;
    }

    public void addRole(Role role) {
        
    }

    public void removeRole(Role role) {

    }

    public boolean hasRole(Role role) {
        return false;
    }

}
