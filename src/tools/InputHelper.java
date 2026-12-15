package tools;

import java.util.Scanner;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.LocalDate;
import validator.Validator;

public class InputHelper {

    private final Scanner sc;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Validator.DATE_FORMAT_PATTERN)
                                                                 .withResolverStyle(ResolverStyle.STRICT); //cần xem xét thêm

    public InputHelper() {
        this.sc = new Scanner(System.in);
    }

    public int readInt(String prompt) {
        while (true) {
            System.out.print(prompt.toUpperCase());
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.err.println(">>> [!] ERROR: PLEASE ENTER A VALID INTEGER.");
            }
        }
    }

    public String readString(String prompt) {
        while (true) {
            System.out.print(prompt.toUpperCase());
            String res = sc.nextLine().trim();
            if (res.isEmpty()) {
                System.err.println(">>> [!] ERROR: STRING CANNOT BE EMPTY.");
                continue;
            }
            return res;
        }
    }

    public double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt.toUpperCase());
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.err.println(">>> [!] ERROR: PLEASE ENTER A VALID DOUBLE VALUE.");
            }
        }
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt.toUpperCase());
            try {
                String input = sc.nextLine().trim();
                return LocalDate.parse(input, formatter);
            } catch (DateTimeParseException e) {
                System.err.println(">>> [!] ERROR: INVALID DATE FORMAT. STANDARD FORMAT IS DD/MM/YYYY.");
            }
        }
    }

    
    public boolean readConfirmation(String prompt) {
        while (true) {
            System.out.print(prompt.toUpperCase() + " (Y/N): ");
            String input = sc.nextLine().trim();
            
            if (input.isEmpty()) {
                System.err.println(">>> [!] ERROR: PLEASE ENTER Y OR N.");
                continue;
            }
            
            String res = input.substring(0, 1).toLowerCase();
            if (res.equals("y")) return true;
            if (res.equals("n")) return false;

            System.err.println(">>> [!] ERROR: INVALID CHOICE. PLEASE ENTER Y OR N.");
        }
    }
    
    /*==================JUST FOR UPDATE FUNCTION================
    START HERE ==> */
    public String readStringForUpdate(String prompt, String oldValue) {
        while (true) {
            System.out.printf("%s [CURRENT: %s] (ENTER TO SKIP): ", prompt.toUpperCase(), oldValue);
            String res = sc.nextLine().trim();
            if (res.isEmpty()) {
                return oldValue;
            }
            return res;
        }
    }

    public int readIntForUpdate(String prompt, int oldValue) {
        while (true) {
            System.out.printf("%s [CURRENT: %d] (ENTER TO SKIP): ", prompt.toUpperCase(), oldValue);
            String res = sc.nextLine().trim();
            if (res.isEmpty()) {
                return oldValue;
            }
            try {
                return Integer.parseInt(res);
            } catch (NumberFormatException e) {
                System.err.println(">>> [!] ERROR: PLEASE ENTER A VALID INTEGER.");
            }
        }
    }
    
    public LocalDate readDateForUpdate(String prompt, LocalDate oldValue) {
        while (true) {
            String formattedOldValue = (oldValue != null) ? oldValue.format(formatter) : "N/A";
            System.out.printf("%s [CURRENT: %s] (ENTER TO SKIP): ", prompt.toUpperCase(), formattedOldValue);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) {
                return oldValue;
            }
            try {
                return LocalDate.parse(input, formatter);
            } catch (DateTimeParseException e) {
                System.err.println(">>> [!] ERROR: INVALID DATE FORMAT. STANDARD FORMAT IS DD/MM/YYYY.");
            }
        }
    }
    /*END HERE ==>*/
    public void close(){
        sc.close();
    }
}