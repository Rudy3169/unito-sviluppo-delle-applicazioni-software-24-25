package catering.businesslogic.staff;

import java.util.ArrayList;

import catering.businesslogic.contract.ContractContext;

public class StaffManager implements StaffFactory{

    private ArrayList<StaffMemberEventReceiver> eventReceivers;

    public StaffMember createStaffMember(StaffMember staffMember) {
        notifyStaffMemberCreated(staffMember);
        return null;
    }

    public StaffMember getStaffMember() { // se viene preso dal DB ok, se restituisce oggetto allora metodo va dentro StaffMember
        return null;
    } 

    public StaffMember modifyStaffMember(StaffMember staffMember) { // vedere se farlo per ogni singolo attributo
        return null;
    } 

    public void deleteStaffMember(StaffMember staffMember) {
        notifyStaffMemberDeleted(staffMember);
    }

    public void addContract(ContractContext contract) {

    }

    public void removeContract() {

    }

    private void notifyStaffMemberCreated(StaffMember staffMember) {
        for (StaffMemberEventReceiver receiver : eventReceivers) {
            receiver.updateStaffMemberCreated(staffMember);
        }
    }

    private void notifyStaffMemberDeleted(StaffMember staffMember) {
        for (StaffMemberEventReceiver receiver : eventReceivers) {
            receiver.updateStaffMemberDeleted(staffMember);
        }
    }

}
