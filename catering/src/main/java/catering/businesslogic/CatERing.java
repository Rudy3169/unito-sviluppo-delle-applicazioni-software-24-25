package catering.businesslogic;

import catering.businesslogic.contract.ContractFactory;
import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.event.EventManager;
import catering.businesslogic.kitchen.KitchenTaskManager;
import catering.businesslogic.menu.MenuManager;
import catering.businesslogic.recipe.RecipeManager;
import catering.businesslogic.shift.ShiftManager;
import catering.businesslogic.staff.StaffFactory;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.user.UserManager;
import catering.businesslogic.vacation.VacationFactory;
import catering.businesslogic.vacation.VacationManager;
import catering.persistence.ContractPersistence;
import catering.persistence.EventPersistence;
import catering.persistence.KitchenTaskPersistence;
import catering.persistence.MenuPersistence;
import catering.persistence.StaffMemberPersistence;
import catering.persistence.VacationPersistence;
import catering.service.ContractVacationService;
import catering.service.StaffContractService;

public class CatERing {
    //TODO: devo fare qualcosa qui?
    //TODO: ha senso richiamare tutti i manager? forse dovrei solo richiamare taskfactory
    private static CatERing singleInstance;

    public static CatERing getInstance() {
        if (singleInstance == null) {
            singleInstance = new CatERing();
        }
        return singleInstance;
    }

    private MenuManager menuMgr;
    private RecipeManager recipeMgr;
    private UserManager userMgr;
    private EventManager eventMgr;
    private KitchenTaskManager kitchenTaskMgr;
    private ShiftManager shiftMgr;
    private ContractFactory contractFactory;
    private StaffFactory staffFactory;
    private VacationFactory vacationFactory;

    private StaffContractService staffContractService;
    private ContractVacationService contractVacationService;

    private MenuPersistence menuPersistence;
    private KitchenTaskPersistence kitchenTaskPersistence;
    private EventPersistence eventPersistence;
    private ContractPersistence contractPersistence;
    private StaffMemberPersistence staffMemberPersistence;
    private VacationPersistence vacationPersistence;


    private CatERing()  {
        menuMgr = new MenuManager();
        recipeMgr = new RecipeManager();
        userMgr = new UserManager();
        eventMgr = new EventManager();
        kitchenTaskMgr = new KitchenTaskManager();
        shiftMgr = new ShiftManager(); 
        contractFactory = new ContractManager();
        staffFactory = new StaffManager();
        vacationFactory = new VacationManager();

        staffContractService = new StaffContractService(staffFactory, contractFactory);
        contractVacationService = new ContractVacationService(contractFactory, vacationFactory);

        menuPersistence = new MenuPersistence();
        kitchenTaskPersistence = new KitchenTaskPersistence();
        eventPersistence = new EventPersistence();
        contractPersistence = new ContractPersistence();
        staffMemberPersistence = new StaffMemberPersistence();
        vacationPersistence = new VacationPersistence();

        menuMgr.addEventReceiver(menuPersistence);
        kitchenTaskMgr.addEventReceiver(kitchenTaskPersistence);
        eventMgr.addEventReceiver(eventPersistence);
        ((ContractManager)contractFactory).addEventReceiver(contractPersistence);
        ((StaffManager)staffFactory).addEventReceiver(staffMemberPersistence);
        ((VacationManager)vacationFactory).addEventReceiver(vacationPersistence);
    }

    public static void main(String[] args) {
        // Get the singleton instance which initializes all managers
        CatERing app = CatERing.getInstance();

        System.out.println("CatERing application initialized successfully.");

        // Log which managers are available
        System.out.println("Available managers:");
        System.out.println("- Menu Manager: " + (app.getMenuManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Recipe Manager: " + (app.getRecipeManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- User Manager: " + (app.getUserManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Event Manager: " + (app.getEventManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Kitchen Task Manager: " + (app.getKitchenTaskManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Shift Manager: " + (app.getShiftManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Staff Manager: " + (app.getStaffFactory() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Contract Manager: " + (app.getContractFactory() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Vacation Manager: " + (app.getVacationFactory()!= null ? "OK" : "NOT AVAILABLE"));

        System.out.println("- Staff & Contract Service: " + (app.getStaffContractService() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Contract & Vacation Service: " + (app.contractVacationService != null ? "OK" : "NOT AVAILABLE"));
    }

    public KitchenTaskManager getKitchenTaskManager() {
        return kitchenTaskMgr; // Return the field that was properly initialized
    }

    public ShiftManager getShiftManager() {
        return shiftMgr;
    }

    public void setShiftManager(ShiftManager shiftMgr) {
        this.shiftMgr = shiftMgr;
    }

    public MenuManager getMenuManager() {
        return menuMgr;
    }

    public void setMenuManager(MenuManager menuMgr) {
        this.menuMgr = menuMgr;
    }

    public RecipeManager getRecipeManager() {
        return recipeMgr;
    }

    public void setRecipeManager(RecipeManager recipeMgr) {
        this.recipeMgr = recipeMgr;
    }

    public UserManager getUserManager() {
        return userMgr;
    }

    public void setUserManager(UserManager userMgr) {
        this.userMgr = userMgr;
    }

    public EventManager getEventManager() {
        return eventMgr;
    }

    public void setEventManager(EventManager eventMgr) {
        this.eventMgr = eventMgr;
    }

    public void setKitchenTaskManager(KitchenTaskManager kitchenTaskMgr) {
        this.kitchenTaskMgr = kitchenTaskMgr;
    }

    public StaffFactory getStaffFactory() {
        return staffFactory;
    }

    public ContractFactory getContractFactory() {
        return contractFactory;
    }

    public VacationFactory getVacationFactory() {
        return vacationFactory;
    }

    public StaffContractService getStaffContractService() {
        return staffContractService;
    }

    public ContractVacationService getContractVacationService() {
        return contractVacationService;
    }

}
