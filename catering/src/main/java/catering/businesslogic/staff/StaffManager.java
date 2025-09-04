package catering.businesslogic.staff;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.persistence.PersistenceException;
import catering.persistence.PersistenceManager;
import catering.util.LogManager;

public class StaffManager implements StaffFactory{

    private static final Logger LOGGER = LogManager.getLogger(StaffManager.class);

    private StaffMember currentStaffMember;

    private ArrayList<StaffMemberEventReceiver> eventReceivers;

    private static Set<Integer> currentUserRoles = new HashSet<>();

    private StaffMember user;

    public enum StaffMemberUpdatedField {
        NAME,
        PHONE_NUMBER,
        EMAIL,
        ADDRESS,
        TAX_ID_CODE
    }

    public enum StaffMemberRole {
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

    public void setUser() {
        user = CatERing.getInstance().getUserManager().getCurrentUser();
    }

    private void setRoles(Set<Integer> roles) {
        currentUserRoles.clear();
        currentUserRoles.addAll(roles);
    }

    private boolean isOwner() {
        return this.user.whoIs().contains(StaffMemberRole.OWNER);
    }

    private boolean isOrganizer() {
        return this.user.whoIs().contains(StaffMemberRole.ORGANIZER);
    }

    private boolean phoneExists(String phone) {
        String query = "SELECT COUNT(*) AS cnt FROM StaffMembers WHERE phone_number = ?";
        final int[] count = {0};
        PersistenceManager.executeQuery(query, rs -> count[0] = rs.getInt("cnt"), phone);
        return count[0] > 0;
    }

    private boolean emailExists(String email) {
        String query = "SELECT COUNT(*) AS cnt FROM StaffMembers WHERE email = ?";
        final int[] count = {0};
        PersistenceManager.executeQuery(query, rs -> count[0] = rs.getInt("cnt"), email);
        return count[0] > 0;
    }

    private boolean taxIdExists(String taxId) {
        String query = "SELECT COUNT(*) AS cnt FROM StaffMembers WHERE tax_id_code = ?";
        final int[] count = {0};
        PersistenceManager.executeQuery(query, rs -> count[0] = rs.getInt("cnt"), taxId);
        return count[0] > 0;
    }

    //TODO: aggiungere controlli sul non modificare, aggiungere, togliere owner
    //TODO: controlli su campi unique

    public int createStaffMember(String name, String phoneNumber, String email) throws UseCaseLogicException {
        return createStaffMember(name, phoneNumber, email, null, null);
    }

    public int createStaffMember(String name, String phoneNumber, String email, String address, String taxIdCode) throws UseCaseLogicException {
        if (!isOwner())
            throw new UseCaseLogicException("Access allowed only to owner");
        if (name == null) {
            throw new UseCaseLogicException("Invalid name");
        }
        if (phoneNumber == null || phoneExists(phoneNumber)) {
            throw new UseCaseLogicException("Invalid phone number");
        }
        if (email == null || emailExists(email)) {
            throw new UseCaseLogicException("Invalid email");
        }
        if (taxIdExists(taxIdCode)) {
            throw new UseCaseLogicException("Invalid tax id");
        }
        LOGGER.info("Creating new staff member with name: " + name + ", phone number: " + phoneNumber
        + ", email: " + email + ", address: " + address + ", tax id code: " + taxIdCode);
        currentStaffMember = new BaseStaffMember(name, phoneNumber, email, address, taxIdCode);
        notifyStaffMemberCreated(currentStaffMember);
        return currentStaffMember.getId();
    }

    public StaffMember selectStaffMember(int idStaffMember) throws UseCaseLogicException {
        LOGGER.info("Selecting staff member (ID: " + idStaffMember + ")");
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        StaffMemberEventReceiver firstReceiver = eventReceivers.get(0);
        currentStaffMember = firstReceiver.findStaffMemberById(idStaffMember);
        if (currentStaffMember == null)
            throw new UseCaseLogicException("No staff member found");
        return currentStaffMember;
    }

    //TODO: si aggiunge un ruolo solo quando si ha un contratto, effettuare check

    public Set<Integer> selectStaffMemberRoles(int idStaffMember) throws UseCaseLogicException {
        LOGGER.info("Selecting roles of staff member (ID: " + idStaffMember + ")");
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        StaffMemberEventReceiver firstReceiver = eventReceivers.get(0);
        setRoles(firstReceiver.findStaffMemberRolesById(idStaffMember));
        return currentUserRoles;
    }

    public void completeStaffMember(int idStaffMember, String address, String taxIdCode) throws UseCaseLogicException {
        if (!isOwner())
            throw new UseCaseLogicException("Access allowed only to owner");
        currentStaffMember = selectStaffMember(idStaffMember);
        if (((BaseStaffMember) currentStaffMember).getAddress() != null)
            throw new UseCaseLogicException("Address already exists");
        if (((BaseStaffMember) currentStaffMember).getTaxIdCode() != null)
            throw new UseCaseLogicException("Tax id code already exists");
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
        if (!isOwner() && !isOrganizer())
            throw new UseCaseLogicException("Access allowed only to owner and organizers");
        currentStaffMember = selectStaffMember(idStaffMember);
        BaseStaffMember baseStaffMember = (BaseStaffMember) currentStaffMember;

        switch(updatedField) {
            case NAME -> {
                if (field instanceof String) {
                    String newName = (String) field;
                    baseStaffMember.setName(newName);
                    LOGGER.info("Changing staff member name");
                }
                else 
                    throw new IllegalArgumentException("Expected a String for NAME");
            }
            case PHONE_NUMBER -> {
                if (field instanceof String) {
                    String newPhoneNumber = (String) field;
                    baseStaffMember.setPhoneNumber(newPhoneNumber);
                    LOGGER.info("Changing staff member phone number");
                }
                else 
                    throw new IllegalArgumentException("Expected a String for PHONE_NUMBER");
            }
            case EMAIL -> {
                if (field instanceof String) {
                    String newEmail = (String) field;
                    baseStaffMember.setEmail(newEmail);
                    LOGGER.info("Changing staff member email");
                }
                else 
                    throw new IllegalArgumentException("Expected a String for EMAIL");
            }
            case ADDRESS -> {
                if (field instanceof String) {
                    String newAddress = (String) field;
                    baseStaffMember.setAddress(newAddress);
                    LOGGER.info("Changing staff member address");
                }
                else 
                    throw new IllegalArgumentException("Expected a String for ADDRESS");
            }
            case TAX_ID_CODE -> {
                if (field instanceof String) {
                    String newTaxIdCode = (String) field;
                    baseStaffMember.setTaxIdCode(newTaxIdCode);
                    LOGGER.info("Changing staff member tax id code");
                }
                else 
                    throw new IllegalArgumentException("Expected a String for TAX_ID_CODE");
            }
        }
        notifyStaffMemberUpdated(baseStaffMember, updatedField);
    }

    public void deleteStaffMember(int idStaffMember) throws UseCaseLogicException {
        if (!isOwner() && !isOrganizer())
            throw new UseCaseLogicException("Access allowed only to owner and organizers");
        LOGGER.info("Deleting staff member (ID: " + idStaffMember + ")"); 
        notifyStaffMemberDeleted(idStaffMember);
    } 

    // TODO: verificare che profilo sia completo
    public void addStaffMemberRole(int idStaffMember, String role) throws UseCaseLogicException {
        if (!isOwner() && !isOrganizer())
            throw new UseCaseLogicException("Access allowed only to owner and organizers");

        if (!StaffMemberRole.existsRole(role) || (StaffMemberRole.valueOf(role.toUpperCase()) == StaffMemberRole.OWNER))
            throw new UseCaseLogicException("Role invalid: " + role);
        StaffMemberRole roleEnum = StaffMemberRole.valueOf(role.toUpperCase());

        currentUserRoles = selectStaffMemberRoles(idStaffMember);

        if (currentUserRoles.contains(StaffMemberRole.OWNER.getId()))
            throw new UseCaseLogicException("Is not possible to modify the owner");

        if (roleEnum == StaffMemberRole.ORGANIZER && !currentUserRoles.isEmpty())
            throw new UseCaseLogicException("The member already has a role, can't become an organizer");

        if (currentUserRoles.contains(StaffMemberRole.ORGANIZER.getId()) && roleEnum != StaffMemberRole.ORGANIZER) 
            throw new UseCaseLogicException("The member is already an organizer, can't have other roles");

        if (currentUserRoles.contains(roleEnum.getId()))
            throw new UseCaseLogicException("The member already has this role");

        LOGGER.info("Adding role to staff member (ID: " + idStaffMember + ")"); 
        notifyStaffMemberRoleAdded(idStaffMember, roleEnum.getId());
    }

    
    public void removeStaffMemberRole(int idStaffMember, String role) throws UseCaseLogicException {
        if (!isOwner() && !isOrganizer())
            throw new UseCaseLogicException("Access allowed only to owner and organizers");

        if (!StaffMemberRole.existsRole(role))
            throw new UseCaseLogicException("Role invalid: " + role);
        StaffMemberRole roleEnum = StaffMemberRole.valueOf(role.toUpperCase());

        currentUserRoles = selectStaffMemberRoles(idStaffMember);

        if (currentUserRoles.contains(StaffMemberRole.OWNER.getId()))
            throw new UseCaseLogicException("Is not possible to modify the owner");

        if (!currentUserRoles.contains(roleEnum.getId()))
            throw new UseCaseLogicException("The member doesn't have this role");

        LOGGER.info("Removing role to staff member (ID: " + idStaffMember + ")");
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
