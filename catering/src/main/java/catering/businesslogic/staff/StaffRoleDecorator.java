package catering.businesslogic.staff;


// abstract per non permettere di essere istanziato
public abstract class StaffRoleDecorator implements StaffMember{

    private StaffMember staffMember;

    public StaffRoleDecorator(StaffMember staffMember) {
        this.staffMember = staffMember;
    }

    public void whoIs() {
        staffMember.whoIs();
    }

}
