import java.util.List;
import java.util.*;
import java.util.Scanner;
import java.io.IOException;

// Frontend class implements the FrontendInterface to handle user interaction
public class Frontend implements FrontendInterface {
    
    private Scanner scanner; // Scanner object to read user input
    private BackendInterface backend; // Reference to backend to process commands
 
    // Constructor initializing scanner and backend reference
    public Frontend(Scanner in, BackendInterface backend) {
        this.scanner = in;
        this.backend = backend;
    }
    
    // Your constructor must have the signature above. This class must rely
    // rely only on the provided Scanner to read input from the user, and must
    // use the provided BackendInterface reference to compute the results
    // of an command requested by the user.
	/**
     * Displays instructions for the syntax of user commands.  And then
     * repeatedly gives the user an opportunity to issue new commands until
     * they enter "quit".  Uses the evaluateSingleCommand method below to
     * parse and run each command entered by the user.  If the backend ever
     * throws any exceptions, they should be caught here and reported to the
     * user.  The user should then continue to be able to issue subsequent
     * commands until they enter "quit".  This method must use the scanner
     * passed into the constructor to read commands input by the user.
     */
    public void runCommandLoop() {
        displayCommandInstructions(); // Show available commands
        while (true) {
            System.out.println("Enter your command: ");
            String command = scanner.nextLine(); // Read user input
            
            if (command.equalsIgnoreCase("quit")) { // Exit condition
                System.out.println("Quitting...");
                break;
            }
            try {
                executeSingleCommand(command); // Process user command
            } catch (Exception e) {
                System.out.println(e.getMessage()); // Handle exceptions gracefully
            }
        }
    }

    /**
     * Displays instructions for the user to understand the syntax of commands
     * that they are able to enter.  This should be displayed once from the
     * command loop, before the first user command is read in, and then later
     * in response to the user entering the command: help.
     *
     * The lowercase words in the following examples are keywords that the
     * user must match exactly in their commands, while the upper case words
     * are placeholders for arguments that the user can specify.  The following
     * are examples of valid command syntax that your frontend should be able
     * to handle correctly.
     *
     * load FILEPATH
     * energy MAX
     * energy MIN to MAX
     * danceability MIN
     * show MAX_COUNT
     * show most recent
     * help
     * quit
     *//**
     * Displays available user commands along with syntax guidance.
     * These commands help the user interact with the program effectively.
     */
    public void displayCommandInstructions() {
        System.out.println("Please choose from the command instructions below");
        System.out.println("load FILEPATH");
        System.out.println("energy MAX");
        System.out.println("energy MIN to MAX");
        System.out.println("danceability MIN");
        System.out.println("show MAX_COUNT");
        System.out.println("show most recent");
        System.out.println("help");
        System.out.println("quit");
    }

    /**
     * This method takes a command entered by the user as input. It parses
     * that command to determine what kind of command it is, and then makes
     * use of the backend (which was passed to the constructor) to update the
     * state of that backend.  When a show or help command are issued, this
     * method prints the appropriate results to standard out.  When a command
     * does not follow the syntax rules described above, this method should
     * print out an error message that describes at least one defect in the
     * syntax of the provided command argument.
     *
     * Some notes on the expected behavior of the different commands:
     *     load: results in backend loading data from specified path
     *     energy: updates backend's range of songs to return
     *                 should not result in any songs being displayed
     *     danceability: updates backend's filter threshold
     *                   should not result in any songs being displayed
     *     show: displays list of songs with currently set thresholds
     *           MAX_COUNT: argument limits the number of song titles displayed
     *           to the first MAX_COUNT in the list returned from backend
     *           most recent: argument displays results returned from the
     *           backend's fiveMost method
     *     help: displays command instructions
     *     quit: ends this program (handled by runCommandLoop method above)
     *           (do NOT use System.exit(), as this will interfere with tests)
     ***
     * Parses user input, executes corresponding backend operations,
     * and handles errors if the input command does not follow expected syntax.
     * 
     * @param command User input command
     */
    public void executeSingleCommand(String command) {
        String[] commandSplit = command.split(" "); // Split command into words
        List<String> Songoutput=null;
	List<String> MAX_COUNT_Songoutput=new ArrayList<>();

        if (commandSplit[0].equalsIgnoreCase("load")) { // Load command
            if (commandSplit.length < 2) {
                System.out.println("Error: Missing filepath argument for 'load' command.");
                return;
            }
            if (commandSplit.length > 2) {
                System.out.println("Error: Too many arguments.");
                return;
            }
            try {
                backend.readData(commandSplit[1]); // Load data from file
                System.out.println("Data loaded successfully");
            } catch (IOException e) {
                System.out.println(e.getMessage()); // Handle file read errors
            }
        }
        
        // Energy command (single max value)
        else if (commandSplit[0].equalsIgnoreCase("energy") && commandSplit.length == 2) {
            try {
                int max = Integer.parseInt(commandSplit[1]); // Parse max energy value
                Songoutput = backend.getRange(0, max);
                System.out.println("Energy command passed successfully");
            } catch (NumberFormatException e) {
                System.out.println("Error: MAX must be a valid number.");
            }
	    System.out.println("Songoutput = " + Songoutput);
	    System.out.println("Length of Songoutput" + Songoutput.size());
        }
        
        // Energy command (range min to max)
        else if (commandSplit[0].equalsIgnoreCase("energy") && commandSplit.length == 4) {
            if (!commandSplit[2].equalsIgnoreCase("to")) {
                System.out.println("Error: Invalid syntax for 'energy MIN to MAX'. Use 'to' between numbers.");
                return;
            }
            try {
                int min = Integer.parseInt(commandSplit[1]);
                int max = Integer.parseInt(commandSplit[3]);
                Songoutput = backend.getRange(min, max);
                System.out.println("Energy MIN to MAX Command passed");
            } catch (NumberFormatException e) {
                System.out.println("Error: MIN and MAX must be valid numbers.");
            }
	    System.out.println("Songoutput =  " + Songoutput);
	    System.out.println("Length of Songoutput" + Songoutput.size());
        }
        
        // Invalid energy command syntax
        else if (commandSplit[0].equalsIgnoreCase("energy") && (commandSplit.length > 4 || commandSplit.length == 1 || commandSplit.length == 3)) {
            System.out.println("Invalid Energy arguments");
        }
        
        // Danceability command
        else if (commandSplit[0].equalsIgnoreCase("danceability")) {
            if (commandSplit.length < 2) {
                System.out.println("Error: Missing threshold argument for 'danceability'.");
                return;
            }
            try {
                int threshold = Integer.parseInt(commandSplit[1]);
                Songoutput = backend.filterSongs(threshold);
                System.out.println("Updated Danceability threshold successfully");
            } catch (NumberFormatException e) {
                System.out.println("Error: Threshold must be a valid number.");
            }
	     System.out.println("Songoutput = " + Songoutput);
	     System.out.println("Length of Songoutput" + Songoutput.size());
        }
        
        // Show command with a numeric max count
        else if (commandSplit[0].equalsIgnoreCase("show") && commandSplit.length == 2) {
            try {
		for (int i = 0; i < Integer.parseInt(commandSplit[1]); i++) {
            		MAX_COUNT_Songoutput.add(Songoutput.get(i));            		
            	}
                System.out.println(MAX_COUNT_Songoutput);		
                System.out.println("Show MAX_COUNT displayed successfully");
            } catch (NumberFormatException e) {
                System.out.println("Error: MAX_COUNT must be a valid number.");
            }
        }
        
        // Show most recent command
        else if (commandSplit[0].equalsIgnoreCase("show") && commandSplit.length == 3) {
            if (!(commandSplit[1].equalsIgnoreCase("most") && commandSplit[2].equalsIgnoreCase("recent"))) {
                System.out.println("Error: Invalid syntax for 'show most recent'.");
                return;
            }
	    Songoutput = backend.fiveMost();
	    
	    // Per the code review, I did not print out the Songoutput from the backend

	    System.out.println("Songoutput =  " + Songoutput);
	    
            System.out.println("Show most recent displayed successfully");
	    System.out.println("Length of Songoutput" + Songoutput.size());
        }
        
        // Help command
        else if (commandSplit[0].equalsIgnoreCase("help")) {
            displayCommandInstructions();
            System.out.println("Instructions displayed");
        }
        
        // Quit command
        else if (commandSplit[0].equalsIgnoreCase("quit")) {
            System.out.println("Quitting...");
        }
        
        // Handle invalid commands
        else {
            System.out.println("Invalid command. Please adhere to the instructions.");
        }
    }
}

