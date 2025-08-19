package catering.businesslogic.staff;

public class Cooker extends StaffRoleDecorator{

    // puoi dichiarare attributi extra personali

    // i metodi che restano uguali non li riscrivi
    // i metodi a cui vuoi aggiungere funzionalità fai override + super
    // puoi aggiungere nuovi metodi personali

    public void whoIs() {
        super.whoIs();
        System.out.println(" and I'm a cooker");
    }
    
}
