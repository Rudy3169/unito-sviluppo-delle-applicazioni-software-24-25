package catering.businesslogic.staff;

import java.util.Set;

import catering.businesslogic.staff.StaffManager.StaffMemberRole;

// abstract per non permettere di essere istanziato
public abstract class StaffRoleDecorator implements StaffMember{

    private StaffMember staffMember;

    public StaffRoleDecorator(StaffMember staffMember) {
        this.staffMember = staffMember;
    }

    public Set<StaffMemberRole> whoIs() {
        return staffMember.whoIs();
    }

    public int getId() {
        return staffMember.getId();
    }

}
