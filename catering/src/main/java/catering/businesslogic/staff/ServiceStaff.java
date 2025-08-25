package catering.businesslogic.staff;

import java.util.HashSet;
import java.util.Set;

import catering.businesslogic.staff.StaffManager.StaffMemberRole;

public class ServiceStaff extends StaffRoleDecorator{

    public ServiceStaff(StaffMember staffMember) {
        super(staffMember);
    }

    // puoi dichiarare attributi extra personali

    // i metodi che restano uguali non li riscrivi
    // i metodi a cui vuoi aggiungere funzionalità fai override + super
    // puoi aggiungere nuovi metodi personali

    public Set<StaffMemberRole> whoIs() {
        Set<StaffMemberRole> roles = new HashSet<>(super.whoIs());
        roles.add(StaffMemberRole.SERVICE_STAFF);
        return roles;
    }

}
