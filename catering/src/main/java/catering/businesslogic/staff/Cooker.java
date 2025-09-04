package catering.businesslogic.staff;

import java.util.HashSet;
import java.util.Set;

import catering.businesslogic.staff.StaffManager.StaffMemberRole;

public class Cooker extends StaffRoleDecorator {

    public Cooker(StaffMember staffMember) {
        super(staffMember);
    }

    public Set<StaffMemberRole> whoIs() {
        Set<StaffMemberRole> roles = new HashSet<>(super.whoIs());
        roles.add(StaffMemberRole.COOKER);
        return roles;
    }

    public int getId() {
        return super.getId();
    }

    /*protected StaffMemberRole getRole() {
        return StaffMemberRole.COOKER;
    }*/
    
}
