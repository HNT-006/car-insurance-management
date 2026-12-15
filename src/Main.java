import controller.Controller;
import repository.CarRepoImp;
import repository.InsuranceRepoImp;
import service.CarInsuranceService;
import tools.FeeCalculator;
import tools.FileHandler;
import tools.InputHelper;
import tools.InputPrompter;
import tools.OutputFormatter;
import tools.sorter.RecordSorter;
import validator.CarValidator;
import validator.InsuranceValidator;
import repository.CarRepoInt;
import repository.InsuranceRepoInt;

public class Main {

    public static void main(String[] args) {
        // 1. Initialize Repositories (Data Layer)
        CarRepoInt carRepo = new CarRepoImp();
        InsuranceRepoInt insRepo = new InsuranceRepoImp();

        // 2. Initialize Tools
        FileHandler fileHandler = new FileHandler();
        RecordSorter recordSorter = new RecordSorter();
        FeeCalculator feeCalculator = new FeeCalculator();
        InputHelper inputHelper = new InputHelper();
        OutputFormatter outputFormatter = new OutputFormatter();

        // 3. Initialize Validators (Business Rules)
        CarValidator carValidator = new CarValidator(carRepo);
        InsuranceValidator insValidator = new InsuranceValidator(insRepo);

        // 4. Initialize Service (Business Logic & Orchestration)
        CarInsuranceService service = new CarInsuranceService(
                carRepo, 
                insRepo, 
                fileHandler, 
                recordSorter, 
                feeCalculator
        );
                

        // 5. Initialize Input Prompter (UI Form Manager)
        InputPrompter prompter = new InputPrompter(
                inputHelper, 
                carValidator, 
                insValidator
        );

        // 6. Initialize Controller (System Dispatcher)
        Controller controller = new Controller(
                service, 
                inputHelper, 
                prompter, 
                outputFormatter
        );

        // 7. Start the Application
        controller.run();
    }
}