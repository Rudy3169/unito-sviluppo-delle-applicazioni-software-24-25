package catering.businesslogic.contactList;

import java.util.ArrayList;

import catering.businesslogic.staff.StaffMember;

public class ContactList {

    private ArrayList<StaffMember> contactList;

    private static ContactList contactListIstance;

    private ContactList(ArrayList<StaffMember> contactList) {
        this.contactList = contactList;
    }

    public static ContactList getIstance() {
        if(contactListIstance == null)
            return new ContactList(new ArrayList<>());
        return contactListIstance;
    }

    public void update(ArrayList<StaffMember> employees) {
        contactList.clear();
        contactList.addAll(employees);
    }

}
