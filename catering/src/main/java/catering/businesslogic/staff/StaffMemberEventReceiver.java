package catering.businesslogic.staff;

public interface StaffMemberEventReceiver {

    public void updateStaffMemberCreated(StaffMember staffMember);

    public StaffMember findStaffMemberById(int idStaffMember);

    public void updateStaffMemberCompleted(StaffMember staffMember);

    public void updateNameChanged(StaffMember staffMember);

    public void updatePhoneNumberChanged(StaffMember staffMember);

    public void updateEmailChanged(StaffMember staffMember);

    public void updateAddressChanged(StaffMember staffMember);

    public void updateTaxIdCodeChanged(StaffMember staffMember);

    public void updateStaffMemberDeleted(int idStaffMember);

}
