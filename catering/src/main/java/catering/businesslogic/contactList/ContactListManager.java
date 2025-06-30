package catering.businesslogic.contactList;

import java.util.ArrayList;

import catering.businesslogic.staff.StaffMember;

public class ContactListManager {

    private StaffRepository staffRepository;

    public ContactList loadContactList() {
        ArrayList<StaffMember> employees = staffRepository.getEmployees();
        ContactList contactList = ContactList.getIstance();
        contactList.update(employees);
        return contactList;
    }

}
