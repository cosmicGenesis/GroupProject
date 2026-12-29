package server;

import server.db.DBControl;
import server.db.DemoData;

import java.io.IOException;
import java.util.Scanner;

/**
 * Hello world!
 *
 */
public class App 
{
	
	private static SimpleServer server;
    public static void main( String[] args ) throws IOException
    {
        //DBSetup - asks only for credentials that aren't in the environment
        Scanner scanner = new Scanner(System.in);
        String uname = System.getenv("EVENTPLANNER_DB_USER");
        if (uname == null || uname.isBlank()) {
            uname = ask(scanner, "DB username (empty for the default): ");
        }
        String pass = System.getenv("EVENTPLANNER_DB_PASSWORD");
        if (pass == null) {
            pass = ask(scanner, "DB password: ");
        }
        // anything other than "true" means false
        boolean debugMode = Boolean.parseBoolean(ask(scanner, "Debug mode? (true/false) : ").trim());
        DBControl.setParams(uname,pass,debugMode);
        DBControl.getInstance(); // create first instance silently
        DemoData.addIfMissing(DBControl.getInstance());

        //Launch server
        server = new SimpleServer(3000);
        server.listen();
    }

    // returns an empty string if there is no input
    private static String ask(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine() : "";
    }
}
