package catering.businesslogic.user;

import java.util.ArrayList;
import java.util.Set;

import catering.businesslogic.staff.StaffMemberEventReceiver;

public class Owner implements User2 {

    private ArrayList<StaffMemberEventReceiver> eventReceivers;

    public boolean isOwner() {
        return true;
    }

    public boolean isUser(int id) {
        StaffMemberEventReceiver firstReceiver = eventReceivers.get(0);
        Set<Integer> role = firstReceiver.findStaffMemberRolesById(id);
        if(role.isEmpty() || !role.contains(0))
            return false;
        return true;
    }

}
