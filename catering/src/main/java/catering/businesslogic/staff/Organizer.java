package catering.businesslogic.staff;

import java.util.ArrayList;
import java.util.Set;

import catering.businesslogic.user.User2;

public class Organizer extends StaffRoleDecorator implements User2 {

    private ArrayList<StaffMemberEventReceiver> eventReceivers;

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


    public void whoIs() {
        super.whoIs();
        System.out.println(" and I'm an organizer");
    }

}
