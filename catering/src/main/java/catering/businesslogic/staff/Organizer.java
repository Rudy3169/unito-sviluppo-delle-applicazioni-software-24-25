package catering.businesslogic.staff;

import catering.businesslogic.user.User2;

public class Organizer extends StaffRoleDecorator implements User2{

    public boolean isOwner() {
        return false;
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
