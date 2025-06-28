package catering.businesslogic.staff;

public interface StaffMemberEventReceiver {

    public void updateStaffMemberCreated(StaffMember staffMember);

    public void updateStaffMemberDeleted(StaffMember staffMember);

}
