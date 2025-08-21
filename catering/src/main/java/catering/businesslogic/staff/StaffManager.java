package catering.businesslogic.staff;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

import catering.businesslogic.UseCaseLogicException;
import catering.util.LogManager;

public class StaffManager implements StaffFactory{

    private static final Logger LOGGER = LogManager.getLogger(StaffManager.class);

    private StaffMember currentStaffMember;

    private ArrayList<StaffMemberEventReceiver> eventReceivers;

    private static Set<Integer> currentUserRoles = new HashSet<>();

    public enum StaffMemberUpdatedField {
        NAME,
        PHONE_NUMBER,
        EMAIL,
        ADDRESS,
        TAX_ID_CODE
    }

    public enum StaffMemberRole {
        // TODO cambiare db
        OWNER(0),
        COOKER(1),
        CHEF(2),
        ORGANIZER(3),
        SERVICE_STAFF(4);

        private final int id; 

        StaffMemberRole(int id) { 
            this.id = id;
        }

        public int getId() { 
            return id;
        }

        private static boolean existsRole(String role) {
            try {
                StaffMemberRole.valueOf(role.toUpperCase());
                return true;
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
    }

    public StaffManager() {
        eventReceivers = new ArrayList<>();
    }

    private void setRoles(Set<Integer> roles) {
        currentUserRoles.clear();
        currentUserRoles.addAll(roles);
    }

    public int createStaffMember(String name, String phoneNumber, String email, String address, String taxIdCode) throws UseCaseLogicException {
        currentStaffMember = new BaseStaffMember(name, phoneNumber, email, address, taxIdCode);
        notifyStaffMemberCreated(currentStaffMember);
        return ((BaseStaffMember)currentStaffMember).getId();
    }

    public StaffMember selectStaffMember(int idStaffMember) throws UseCaseLogicException {
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        StaffMemberEventReceiver firstReceiver = eventReceivers.get(0);
        currentStaffMember = firstReceiver.findStaffMemberById(idStaffMember);
        if (currentStaffMember == null)
            throw new IllegalStateException("No staff member found");
        return currentStaffMember;
    }

    public Set<Integer> selectStaffMemberRoles(int idStaffMember) throws UseCaseLogicException {
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        StaffMemberEventReceiver firstReceiver = eventReceivers.get(0);
        setRoles(firstReceiver.findStaffMemberRolesById(idStaffMember));
        if (currentUserRoles.isEmpty())
            throw new IllegalStateException("No role found");
        return currentUserRoles;
    }

    public void completeStaffMember(int idStaffMember, String address, String taxIdCode) throws UseCaseLogicException {
        currentStaffMember = selectStaffMember(idStaffMember);
        if (((BaseStaffMember) currentStaffMember).getAddress() != null)
            throw new UseCaseLogicException("Esiste già un indirizzo");
        if (((BaseStaffMember) currentStaffMember).getTaxIdCode() != null)
            throw new UseCaseLogicException("Esiste già un codice fiscale");
        ((BaseStaffMember) currentStaffMember).setAddress(address);
        ((BaseStaffMember) currentStaffMember).setTaxIdCode(taxIdCode);
        notifyStaffMemberCompleted(currentStaffMember);
    }

    public void modifyStaffMemberName(int idStaffMember, String name) throws UseCaseLogicException {
        modifyStaffMember(idStaffMember, name, StaffMemberUpdatedField.NAME);
    }

    public void modifyStaffMemberPhoneNumber(int idStaffMember, String phoneNumber) throws UseCaseLogicException {
        modifyStaffMember(idStaffMember, phoneNumber, StaffMemberUpdatedField.PHONE_NUMBER);
    }

    public void modifyStaffMemberAddress(int idStaffMember, String address) throws UseCaseLogicException {
        modifyStaffMember(idStaffMember, address, StaffMemberUpdatedField.ADDRESS);
    }

    public void modifyStaffMembertaxIdCode(int idStaffMember, String taxIdCode) throws UseCaseLogicException {
        modifyStaffMember(idStaffMember, taxIdCode, StaffMemberUpdatedField.TAX_ID_CODE);
    }

    private void modifyStaffMember(int idStaffMember, Object field, StaffMemberUpdatedField updatedField) throws UseCaseLogicException {
        currentStaffMember = selectStaffMember(idStaffMember);
        BaseStaffMember baseStaffMember = (BaseStaffMember) currentStaffMember;

        switch(updatedField) {
            case NAME -> {
                if (field instanceof String) {
                    String newName = (String) field;
                    baseStaffMember.setName(newName);
                }
                else 
                    throw new IllegalArgumentException("Expected a String for NAME");
            }
            case PHONE_NUMBER -> {
                if (field instanceof String) {
                    String newPhoneNumber = (String) field;
                    baseStaffMember.setName(newPhoneNumber);
                }
                else 
                    throw new IllegalArgumentException("Expected a String for PHONE_NUMBER");
            }
            case EMAIL -> {
                if (field instanceof String) {
                    String newEmail = (String) field;
                    baseStaffMember.setName(newEmail);
                }
                else 
                    throw new IllegalArgumentException("Expected a String for EMAIL");
            }
            case ADDRESS -> {
                if (field instanceof String) {
                    String newAddress = (String) field;
                    baseStaffMember.setName(newAddress);
                }
                else 
                    throw new IllegalArgumentException("Expected a String for ADDRESS");
            }
            case TAX_ID_CODE -> {
                if (field instanceof String) {
                    String newTaxIdCode = (String) field;
                    baseStaffMember.setName(newTaxIdCode);
                }
                else 
                    throw new IllegalArgumentException("Expected a String for TAX_ID_CODE");
            }
        }

        notifyStaffMemberUpdated(baseStaffMember, updatedField);
    }

    public void deleteStaffMember(int idStaffMember) throws UseCaseLogicException {
        notifyStaffMemberDeleted(idStaffMember);
    } 

    public void addStaffMemberRole(int idStaffMember, String role) throws UseCaseLogicException {
        if (!StaffMemberRole.existsRole(role) || (StaffMemberRole.valueOf(role.toUpperCase()) == StaffMemberRole.OWNER))
            throw new UseCaseLogicException("Ruolo non valido: " + role);
        StaffMemberRole roleEnum = StaffMemberRole.valueOf(role.toUpperCase());

        currentUserRoles = selectStaffMemberRoles(idStaffMember);

        if (roleEnum == StaffMemberRole.ORGANIZER && !currentUserRoles.isEmpty())
            throw new UseCaseLogicException("Un membro con altri ruoli non può diventare ORGANIZER");

        if (currentUserRoles.contains(StaffMemberRole.ORGANIZER.getId()) && roleEnum != StaffMemberRole.ORGANIZER) 
            throw new UseCaseLogicException("Un membro ORGANIZER non può avere altri ruoli");

        if (currentUserRoles.contains(roleEnum.getId()))
            throw new UseCaseLogicException("Lo staff member ha già questo ruolo");

        notifyStaffMemberRoleAdded(idStaffMember, roleEnum.getId());
    }

    
    public void removeStaffMemberRole(int idStaffMember, String role) throws UseCaseLogicException {
        if (!StaffMemberRole.existsRole(role))
            throw new UseCaseLogicException("Ruolo non valido: " + role);
        StaffMemberRole roleEnum = StaffMemberRole.valueOf(role.toUpperCase());

        currentUserRoles = selectStaffMemberRoles(idStaffMember);

        if (!currentUserRoles.contains(roleEnum.getId()))
            throw new UseCaseLogicException("Lo staff member non possiede questo ruolo");

        notifyStaffMemberRoleRemoved(idStaffMember, roleEnum.getId());
    }

    public void addEventReceiver(StaffMemberEventReceiver receiver) {
        eventReceivers.add(receiver);
    }

    public void removeEventReceiver(StaffMemberEventReceiver receiver) {
        eventReceivers.remove(receiver);
    }

    private void notifyStaffMemberCreated(StaffMember staffMember) {
        for (StaffMemberEventReceiver receiver : eventReceivers) {
            receiver.updateStaffMemberCreated(staffMember);
        }
    }

    private void notifyStaffMemberCompleted(StaffMember staffMember) {
        for (StaffMemberEventReceiver receiver : eventReceivers) {
            receiver.updateStaffMemberCompleted(staffMember);
        }
    }

    private void notifyStaffMemberUpdated(StaffMember staffMember, StaffMemberUpdatedField updatedField) {
        for (StaffMemberEventReceiver receiver : eventReceivers) {
            switch(updatedField) {
                case NAME -> receiver.updateNameChanged(staffMember);
                case PHONE_NUMBER -> receiver.updatePhoneNumberChanged(staffMember);
                case EMAIL -> receiver.updateEmailChanged(staffMember);
                case ADDRESS -> receiver.updateAddressChanged(staffMember);
                case TAX_ID_CODE -> receiver.updateTaxIdCodeChanged(staffMember);
            }
        }
    }

    private void notifyStaffMemberDeleted(int idStaffMember) {
        for (StaffMemberEventReceiver receiver : eventReceivers) {
            receiver.updateStaffMemberDeleted(idStaffMember);
        }
    }

    private void notifyStaffMemberRoleAdded(int idStaffMember, int idRole) {
        for (StaffMemberEventReceiver receiver : eventReceivers) {
            receiver.updateStaffMemberRoleAdded(idStaffMember, idRole);
        }
    }

    private void notifyStaffMemberRoleRemoved(int idStaffMember, int idRole) {
        for (StaffMemberEventReceiver receiver : eventReceivers) {
            receiver.updateStaffMemberRoleRemoved(idStaffMember, idRole);
        }
    }

}
