package catering.businesslogic.staff;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import catering.businesslogic.staff.StaffManager.StaffMemberRole;

public class Organizer extends StaffRoleDecorator {

    private ArrayList<StaffMemberEventReceiver> eventReceivers;

    public Organizer(StaffMember staffMember) {
        super(staffMember);
    }

    public boolean isOwner() {
        return false;
    }

    public boolean isUser(int id) {
        StaffMemberEventReceiver firstReceiver = eventReceivers.get(0);
        Set<Integer> role = firstReceiver.findStaffMemberRolesById(id);
        if(role.isEmpty() || !role.contains(3))
            return false;
        return true;
    }

    // puoi dichiarare attributi extra personali

    // i metodi che restano uguali non li riscrivi
    // i metodi a cui vuoi aggiungere funzionalità fai override + super
    // puoi aggiungere nuovi metodi personali

    public Set<StaffMemberRole> whoIs() {
        Set<StaffMemberRole> roles = new HashSet<>(super.whoIs());
        roles.add(StaffMemberRole.ORGANIZER);
        return roles;
    }

}
