package catering.businesslogic.staff;

import java.util.Set;

public interface StaffMemberEventReceiver {

    public void updateStaffMemberCreated(StaffMember staffMember);

    public StaffMember findStaffMemberById(int idStaffMember);

    public Set<Integer> findStaffMemberRolesById(int idStaffMember);

    public void updateStaffMemberCompleted(StaffMember staffMember);

    public void updateNameChanged(StaffMember staffMember);

    public void updatePhoneNumberChanged(StaffMember staffMember);

    public void updateEmailChanged(StaffMember staffMember);

    public void updateAddressChanged(StaffMember staffMember);

    public void updateTaxIdCodeChanged(StaffMember staffMember);

    public void updateStaffMemberDeleted(int idStaffMember);

    public void updateStaffMemberRoleAdded(int idStaffMember, int idRole);

    public void updateStaffMemberRoleRemoved(int idStaffMember, int idRole);

}
