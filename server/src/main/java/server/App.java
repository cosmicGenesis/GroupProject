package server;

import entities.data.users.Client;
import server.db.DBControl;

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
        //DBSetup
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter DB credentials:");
        System.out.print("Username: ");
        String uname = scanner.nextLine();
        System.out.print("Password: ");
        String pass = scanner.nextLine();
        System.out.print("Debug mode? (true/false) : ");
        boolean debugMode = scanner.nextBoolean();
        DBControl.setParams(uname,pass,debugMode);
        DBControl.getInstance(); // create first instance silently

        //Launch server
        server = new SimpleServer(3000);
        server.listen();
    }
}
