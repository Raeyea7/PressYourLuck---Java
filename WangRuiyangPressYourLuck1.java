
import java.util.Scanner; // import Scanner for the user input
import java.util.Random; // import Random for generating random numbers
import java.io.*; // import file I/O for handling the files

public class WangRuiyangPressYourLuck1{ // State the class name

    // Game constants
    public static final int TOTAL_CONTESTANTS = 2; // Total players of the game (user + AI)
    public static final int MAX_WHAMMIES = 4; // Max whammies for elimination
    public static final int MAX_QUESTIONS = 7; // Total questions per game round
    public static final int SPINS_CORRECT = 3; // Spins awarded for each correct answers
    public static final int SPINS_WRONG = 1; // // Spins awarded for each wrong answers

    // Colour constants
    public static final String RESET = "\033[0m"; // The constant used to RESET the color
    public static final String RED = "\033[0;31m"; // The constant for showing RED in text
    public static final String GREEN = "\033[0;32m"; // The constant for showing GREEN in text
    public static final String BLUE = "\033[0;34m"; // The constant for showing BLUE in text
    public static final String PURPLE = "\033[0;35m"; // The constant for showing PURPLE in text
    public static final String CYAN = "\033[0;36m"; // The constant for showing CYAN in text
    public static final String WHITE_BOLD = "\033[1;37m"; // The constant for showing BOLD WHITE in text
    public static final String RED_BOLD = "\033[1;31m"; // The constant for showing BOLD RED in text
    public static final String GREEN_BOLD = "\033[1;32m"; // The constant for showing BOLD GREEN in text
    public static final String YELLOW_BOLD = "\033[1;33m"; // The constant for showing BOLD YELLOW in text
    public static final String BLUE_BOLD = "\033[1;34m"; // The constant for showing BOLD BLUE in text
    public static final String CYAN_BOLD = "\033[1;36m"; // The constant for showing BOLD CYAN in text

    // Game global variables
    public static int userLastPos = -1; // Last spin outcome (board position) for the user
    public static int aiLastPos = -1; // Last spin outcome (board position) for the AI
    public static int playerWins = 0; // Total user wins counter
    public static int computerWins = 0; // Total AI wins counter
    public static int currentRound = 0; // Current game round number
    public static boolean userPassedAllSpins = false; // Flag for the user spin transfer

    // Some other constants for the game
    public static final boolean[] RECEIVED_SPINS = {false, false}; // Flag for spin receipt for both AI and the user
    public static final int GAMEBOARD_SIZE = 18; // Number of elements on the designed gameboard
    public static final int MAX_OPTIONS = 4; // Multiple choice questions per question
    public static final int WHAMMIES_THRESHOLD = 3; // Whammies count before forcing AI to transfer its remaining spin(s) to the user
    public static final int MAX_ATTEMPTS = 3; // Max input attempts allowed

    public static final String QUESTIONS_FILE = "questions.txt"; // The file that stores all the questions
    public static final String GAMEBOARD_FILE = "gameboard.txt"; // The file that stores all the elements (prizes) that are on the gameboard
    public static final String RESULTS_FILE = "game_results.txt"; // The file that stores all the game data

    /**
     * Main game entry point
     * @param args Command-line arguments
     * @throws Exception For file handling errors
     */
    public static void main(String[] args) throws Exception {

        // Game initialization
        // Print game title and rules
        System.out.println(RED_BOLD +"WELCOME "+ RESET + YELLOW_BOLD + "TO " + RESET + GREEN_BOLD + "PRESS YOUR LUCK!!!" + RESET);
        System.out.println(PURPLE + "RULES" + RESET);
        System.out.println(
                """
                        1. You will play against my AI during this game, try your best to beat it and get a lot money and best prizes!
                        2. Get spins by answering questions: Each correct answer will worth 3 spins, each wrong answer will worth 1 spin. There will be 7 questions in total.
                        3. After answering all the questions, between you and AI, whoever has the less spins will go first to spin on the designed gameboard.
                        4. Check out your corresponding spin summary box and list frequently to know what did you get on this gameboard.
                        5. If you hit the 'Whammy', you will lose all your accumulated prizes and money, all the rewards will restart to accumulate at 0. The same as AI.
                        6. If you want to give up spinning in order to avoid risks or whatever, you should transfer all your remaining spins to the AI in order to use all the spins.
                        7. If you hit the 'Whammy' for a total of 4 times, you will be eliminated from the game. That means AI will win this round of game. The same as AI.
                        8. If you and AI meet the 'sudden death' condition (You have more money but less prizes. You have more prizes but less money. You have exactly the same amount of money and prizes compared to the AI),\s
                        You two will see a sudden death question that has been randomly picked from those 7 questions. Whenever only one of you two gets the final correct answer, that contestant who gets the correct answer\s
                        will win this round of game.
                        9. After seeing all your results on the box, that means this round of the game is coming to an end.
                        Please refer to the game proposal for more rules of the game.""");

        // Create a new Scanner and Random (Initialize core game objects)
        Scanner input = new Scanner(System.in); // Scanner for the user input
        Random randomGenerator = new Random(); // Random for the random number generator

        // Game data arrays
        // Player information
        final String[] playerNames = {CYAN + "Contestant #1 (User)" + RESET, CYAN + "Contestant #2 (Computer)" + RESET};
        // Multiple choices questions, options, and answers storage
        final String[] questions = new String[MAX_QUESTIONS];
        final String[] optionA = new String[MAX_QUESTIONS];
        final String[] optionB = new String[MAX_QUESTIONS];
        final String[] optionC = new String[MAX_QUESTIONS];
        final String[] optionD = new String[MAX_QUESTIONS];
        final String[] correctAnswers = new String[MAX_QUESTIONS];
        // Gameboard setup
        final String[] gameboard = new String[GAMEBOARD_SIZE];

        // Player state tracking
        int[] playerSpins = {0, 0}; // Spin counts (User and AI)
        int[] playerCash = {0, 0}; // Accumulated cash amounts (User and AI)
        int[] whammiesCount = {0, 0}; // Whammies hit counter (User and AI)
        boolean[] activePlayers = {true, true}; // Player status (User and AI)
        int[] chipsCount = {0, 0}; // Player chip prizes counter (User and AI)
        int[] teaCount = {0, 0}; // Player bubble tea prizes counter (User and AI)

        // Load game contents from the files (question & gameboard)
        questionRound(QUESTIONS_FILE, questions, optionA, optionB, optionC, optionD, correctAnswers);
        gameboardElements(GAMEBOARD_FILE, gameboard);

        // Display welcome page
        welcomePage();

        // Clear previous game results file
        try (PrintWriter clear = new PrintWriter(RESULTS_FILE)) {
            clear.print("");  // Clear previous file contents
        } catch (Exception e) {
            System.out.println("Could not clear results file."); // Output the error message if it can not clear the previous file contents
        }

        // Condition to control the game (continue or stop)
        boolean stopGame;

        do {
            // Starting new round
            currentRound++; // Increment round counter
            gameStateUpdates(playerSpins, playerCash, whammiesCount, activePlayers, chipsCount, teaCount); // Reset the game state
            System.out.println(CYAN_BOLD + "\n=== ROUND #" + currentRound + " ===" + RESET); // Output the game round number
            gameboard(); // Display gameboard
            gameInitialization(input, playerNames); // Player initialization

            questionRounds(input, randomGenerator, questions, optionA, optionB, optionC, optionD, correctAnswers, playerSpins); // Calling question handling method
            // Calling playBoardRounds method for the main gameboard plays
            gameboardSpinning(input, randomGenerator, gameboard, playerNames, playerSpins, playerCash, whammiesCount, activePlayers, chipsCount, teaCount);

            // Capture the return value from declareWinner (Winner determination)
            int[] winnerInfo = declareWinner(playerCash, whammiesCount, playerNames, chipsCount, teaCount, input, randomGenerator,
                    questions, optionA, optionB, optionC, optionD, correctAnswers, activePlayers);

            int winner = winnerInfo[0]; // Winner index
            boolean suddenDeath = (winnerInfo[1] == 1); // Sudden death flag

            // Pass the required information to gameResults (Record game result
            gameResults(RESULTS_FILE, currentRound, playerCash, chipsCount, teaCount, suddenDeath, winner, whammiesCount, playerWins, computerWins);

            // Display winning counters for both of the contestants
            System.out.println(CYAN_BOLD + "\n ========== Total Wins of the game ==========" + RESET);
            System.out.println("You: " + playerWins);
            System.out.println("AI: " + computerWins);

            stopGame = !checkPlayAgain(input); // Check for replay

        } while (!stopGame); // The do-while loop of the main game until user quits

        // Exit message with some final scores and closing statements
        System.out.println(GREEN_BOLD + "╔════════════════════════════════════════════╗");
        System.out.println("║           " + YELLOW_BOLD + "THANK YOU FOR PLAYING!" + GREEN_BOLD + "           ║");
        System.out.println("╟────────────────────────────────────────────╢");
        System.out.println("║ " + CYAN_BOLD + "PRESS YOUR LUCK - CREATED BY MINGYANG WANG" + GREEN_BOLD + " ║");
        System.out.println("║                                            ║");
        System.out.printf("║ %-56s ║%n", PURPLE + "Final score - You: " + playerWins + " wins" + GREEN_BOLD);
        System.out.printf("║ %-56s ║%n", PURPLE + "              AI: " + computerWins + " wins" + GREEN_BOLD);
        System.out.println("║                                            ║");
        System.out.println("║ " + BLUE_BOLD + "See you next time! Goodbye! (^_^)/" + GREEN_BOLD + "         ║"); // Exit graphics and messages
        System.out.println("╚════════════════════════════════════════════╝" + RESET); // Closing this UI

        input.close(); // Close the scanner
    }

    /**
     * Prompts the user to play another round
     * @param input Scanner object for user input
     * @return true if user wants to play again, false to end the whole game
     */

    public static boolean checkPlayAgain(Scanner input) {
        int attempts = 0; // Initialize the counter for attempts
        while (attempts < MAX_ATTEMPTS) { // While loop until reached the max attempts
            // Prompt the user with colored text
            System.out.print(BLUE_BOLD + "Do you want to play again? (Y/N): " + RESET);
            // Read, remove all the spaces, and lowercase the user input
            String response = input.nextLine().trim().toLowerCase();

            if (response.equals("y") || response.equals("yes")) {
                return true; // User wants to play again
            } else if (response.equals("n") || response.equals("no")) {
                return false; // User doesn't want to play again (wants to exit)
            }

            // Show the error message for the invalid input
            System.out.println(RED + "Invalid input! Please enter Y or N." + RESET);
            attempts++; // Increment attempt counter
        }
        System.out.println(RED + "Maximum attempts reached. Exiting game..." + RESET); // Exit after the max invalid user inputs
        return false; // Exit
    }

    /**
     * Prints the gameboard with legend, spaces, prizes, and player positions
     * Displays the actual gameboard layout with color-coded elements and player markers (no player markers on the starting page)
     */
    public static void gameboard() {

        // Output the legend (Telling which marker is for which player's position on the gameboard) - A box
        System.out.println("————————————————————————————————————————————");
        System.out.println("|" + "                                          " + "|");
        System.out.println("|" + "                  " + YELLOW_BOLD + "LEGEND" + RESET + "                  " + "|");
        System.out.println("|" + CYAN_BOLD + " ⭐ - Your position" + RESET + "    " + RED_BOLD + "🔴 - AI's position " + RESET + "|");
        System.out.println("|" + "                                          " + "|");
        System.out.println("————————————————————————————————————————————");

        // Print entire gameboard with multiple sections (A gameboard layout) - connects with the method printingStars below
        System.out.println(
                "|———————————|———————————|———————————|———————————|———————————|———————————|\n" +
                        "| "+CYAN+"1 BUBBLE"+RESET+"  | "+GREEN+"$1,200"+RESET+"    | "+RED_BOLD+"WHAMMY!"+RESET+"   | "+BLUE+"$1,500"+RESET+"    | "+GREEN+"$1,000"+RESET+"    | "+BLUE+"$500"+RESET+"      |\n" +
                        "| "+CYAN+"TEA"+RESET+"       |           |           | "+BLUE+"+ 1 SPIN"+RESET+"  |           | "+BLUE+"+ 1 SPIN"+RESET+"  |\n" +
                        "|" + printMarks(0) + "|" + printMarks(1) + "|" + printMarks(2) + "|" + printMarks(3) + "|" + printMarks(4) + "|" + printMarks(5) + "|\n" +
                        "|———————————|———————————|———————————|———————————|———————————|———————————|\n" +
                        "| "+RED_BOLD+"WHAMMY!"+RESET+"   |                                               | "+GREEN+"$750"+RESET+"      |\n" +
                        "|           |                   "+RED_BOLD+"P R E S S"+RESET+"                   |           |\n" +
                        "|" + printMarks(6) + "|                                               |" + printMarks(7) + "|\n" +
                        "|———————————|———————————————————————————————————————————————|———————————|\n" +
                        "| "+GREEN+"$1,250"+RESET+"    |                                               | "+GREEN+"$1,500"+RESET+"    |\n" +
                        "|           |                    "+YELLOW_BOLD+"Y O U R"+RESET+"                    |           |\n" +
                        "|" + printMarks(8) + "|                                               |" + printMarks(9) + "|\n" +
                        "|———————————|———————————————————————————————————————————————|———————————|\n" +
                        "| "+BLUE_BOLD+"$1,750"+RESET+"    |                                               | "+RED_BOLD+"WHAMMY!"+RESET+"   |\n" +
                        "| "+BLUE_BOLD+"+ 1 SPIN"+RESET+"  |                    "+BLUE_BOLD+"L U C K !"+RESET+"                  |           |\n" +
                        "|" + printMarks(10) + "|                                               |" + printMarks(11) + "|\n" +
                        "|———————————|———————————————————————————————————————————————|———————————|\n" +
                        "| "+BLUE+"$1,400"+RESET+"    | "+RED_BOLD+"WHAMMY!"+RESET+"   | "+GREEN+"$1,500"+RESET+"    | "+CYAN_BOLD+"DOUBLE "+RESET+"   | "+GREEN+"$1,000"+RESET+"    | "+YELLOW_BOLD+"1 BAG OF "+RESET+" |\n" +
                        "| "+BLUE+"+ 1 SPIN"+RESET+"  |           |           | "+CYAN_BOLD+"MONEY $_$"+RESET+" |           | "+YELLOW_BOLD+"CHIPS"+RESET+"     |\n" +
                        "|" + printMarks(17) + "|" + printMarks(16) + "|" + printMarks(15) + "|" + printMarks(14) + "|" + printMarks(13) + "|" + printMarks(12) + "|\n" +
                        "|———————————|———————————|———————————|———————————|———————————|———————————|");
    }

    /**
     * Generates marker symbols of both User and AI for gameboard positions
     * @param index Current board position being evaluated
     * @return Formatted star symbol for User, red circle for AI, or blank space (formatting)
     */
    public static String printMarks(int index) {

        if (index == userLastPos) { // Check if current position matches the User's last move on the gameboard
            return "     ⭐    "; // Return a yellow star symbol with spaces to show the current position of User on the gameboard and for formatting
        } else if (index == aiLastPos) { // // Check if current position matches the AI's last move on the gameboard
            return "     🔴    "; // // Return a red circle symbol with spaces to show the current position of AI on the gameboard and for formatting
        } else { //     // Handle positions that are not occupied by recent moves from both User and AI
            return "           "; // If so, only return spaces for formatting
        }
    }

    /**
     * Displayed a visualized name of this game in colored ASCII art (Welcome Message)
     */
    public static void welcomePage() {

        // Print RED_BOLD colored "PRESS" ASCII art
        System.out.println(RED_BOLD +
                "██████╗ ██████╗ ███████╗███████╗███████╗██╗\n" +
                "██╔══██╗██╔══██╗██╔════╝██╔════╝██╔════╝██║\n" +
                "██████╔╝██████╔╝█████╗  ███████╗███████╗██║\n" +
                "██╔═══╝ ██╔══██╗██╔══╝  ╚════██║╚════██║╚═╝\n" +
                "██║     ██║  ██║███████╗███████║███████║██╗\n" +
                "╚═╝     ╚═╝  ╚═╝╚══════╝╚══════╝╚══════╝╚═╝\n" + RESET +
                BLUE_BOLD + // Print BLUE_BOLD colored "YOUR" ASCII art

                "██╗   ██╗ ██████╗ ██╗   ██╗██████╗ ██╗ \n" +
                "╚██╗ ██╔╝██╔═══██╗██║   ██║██╔══██╗██║\n" +
                " ╚████╔╝ ██║   ██║██║   ██║██████╔╝██║\n" +
                "  ╚██╔╝  ██║   ██║██║   ██║██╔══██╗╚═╝\n" +
                "   ██║   ╚██████╔╝╚██████╔╝██║  ██║██╗\n" +
                "   ╚═╝    ╚═════╝  ╚═════╝ ╚═╝  ╚═╝╚═╝\n" + RESET +

                YELLOW_BOLD + // Print YELLOW_BOLD colored "LUCK" ASCII art
                "██╗      ██╗   ██╗ ██████╗ ██╗  ██╗██╗\n" +
                "██║      ██║   ██║██╔════╝ ██║ ██╔╝██║\n" +
                "██║      ██║   ██║██║      ████╔╝  ██║\n" +
                "██║      ██║   ██║██║   ██╗██╔═██╗ ╚═╝\n" +
                "███████╗ ╚██████╔╝╚██████╔╝██║  ██╗██╗\n" +
                "╚══════╝  ╚═════╝  ╚═════╝ ╚═╝  ╚═╝╚═╝\n" + RESET
        );
    }
    /**
     * Loads quiz questions and options from a file into arrays.
     * File format: Each question set occupies 6 consecutive lines - question, option A, option B, option C, option D, correct answer.
     *
     * @param filename       Name of the file containing questions
     * @param questions      Array to store question texts
     * @param optionA        Array to store option A texts
     * @param optionB        Array to store option B texts
     * @param optionC        Array to store option C texts
     * @param optionD        Array to store option D texts
     * @param correctAnswers Array to store correct answer letters (A/B/C/D)
     * @throws Exception If file not found or I/O error occurs
     */
    public static void questionRound(String filename, String[] questions, String[] optionA, String[] optionB, String[] optionC, String[] optionD,
                                        String[] correctAnswers) throws Exception {

        Scanner fileScan = new Scanner(new File(filename)); // Create a scanner to read from a specific file

        // Loop through maximum number of questions
        for(int i = 0; i < MAX_QUESTIONS; i++) {
            questions[i] = fileScan.nextLine(); // Read the question text from the file
            optionA[i] = fileScan.nextLine(); // Read the option A from the file
            optionB[i] = fileScan.nextLine(); // Read the option B from the file
            optionC[i] = fileScan.nextLine(); // Read the option C from the file
            optionD[i] = fileScan.nextLine(); // Read the option D from the file
            correctAnswers[i] = fileScan.nextLine(); // // Read the correct answer option letter from the file
        }
        fileScan.close(); // Close the file scanner after reading all the information from that file
    }

    /**
     * Loads all the gameboard elements from a specified file
     * Reads exactly GAMEBOARD_SIZE lines into the provided array
     *
     * @param filename   Path to the gameboard text file
     * @param gameboard  Array to store loaded gameboard elements and contents
     * @throws Exception If file I/O fails (e.g., missing file or read error)
     */
    public static void gameboardElements(String filename, String[] gameboard) throws Exception {

        // Create a file Scanner to read from a specific file
        Scanner fileScan = new Scanner(new File(filename));

        // Iterate over each gameboard position (element) from 0 to the GAMEBOARD_SIZE - 1
        for(int i = 0; i < GAMEBOARD_SIZE; i++) {

            // Read next line from this file into the gameboard array
            gameboard[i] = fileScan.nextLine();
        }
        fileScan.close(); // Close the file reading scanner at the end
    }

    /**
     * Writes game results for each game round to a file in append mode
     * @param filename         Output file name
     * @param round            Current round number
     * @param playerCash       Array of cash amounts [user, AI]
     * @param chipsCount       Array of chip prizes [user, AI]
     * @param teaCount         Array of tea prizes [user, AI]
     * @param suddenDeath      Whether sudden death occurred
     * @param suddenDeathWinner Winner index (0=user, 1=AI) if sudden death
     * @param whammiesCount    Array of whammies counts [user, AI]
     * @param playerWins       Total user wins so far
     * @param computerWins     Total AI wins so far
     * @throws Exception       If file writing fails
     */
    public static void gameResults(String filename, int round, int[] playerCash, int[] chipsCount, int[] teaCount, boolean suddenDeath, int suddenDeathWinner,
                                   int[] whammiesCount, int playerWins, int computerWins) throws Exception {
        PrintWriter fileWriter = new PrintWriter(new FileWriter(filename, true)); // Append mode (Create PrintWriter and preserves all the existing data)

        // Round header
        fileWriter.println("-- round number " + round + " --");

        // Total money Section (Both User and AI)
        fileWriter.println("Money:");
        fileWriter.println("User: " + playerCash[0]); // User cash
        fileWriter.println("AI: " + playerCash[1]); // AI cash
        fileWriter.println(); // Blank line

        // Total prizes Section (Both User and AI) (Chips + Bubble tea)
        fileWriter.println("Prize Count:");
        fileWriter.println("User: " + (chipsCount[0] + teaCount[0])); // Total prizes for User
        fileWriter.println("AI: " + (chipsCount[1] + teaCount[1])); // Total prizes for AI
        fileWriter.println(); // Blank line

        // Sudden death section using if/else statements (Write sudden death status and winner)
        if (suddenDeath) {
            fileWriter.println("Sudden Death - YES");

            // Determine the final winner based on the index
            if (suddenDeathWinner == 0) {
                fileWriter.println("  - User won");
            } else {
                fileWriter.println("  - AI won");
            }
        } else {
            fileWriter.println("Sudden Death - NO"); // Output the message and skip this part if there is no sudden death round in this game round
        }
        fileWriter.println(); // Blank line

        // Whammies counts
        fileWriter.println("Whammies Count:");
        fileWriter.println("User: " + whammiesCount[0]); // User total whammies
        fileWriter.println("AI: " + whammiesCount[1]); // AI total whammies
        fileWriter.println(); // Blank line

        // Total wins
        fileWriter.println("Total Wins");
        fileWriter.println("User: " + playerWins); // User total wins
        fileWriter.println("AI: " + computerWins); // AI total wins
        fileWriter.println(); // Blank line between rounds

        fileWriter.close(); // Close the file writer
    }

    /**
     * Initializes the game by prompting the user for their name, validating the input, and storing the formatted name
     * @param input       Scanner for user input
     * @param playerNames Array to store player names (index 0 for current player)
     */
    public static void gameInitialization(Scanner input, String[] playerNames) {
        boolean validName = false; // To check if the user input (their names) are valid
        String name = ""; // The variable to store raw name input

        // Continue to prompt the user until a valid name is provided
        while (!validName) {
            // Display a colored prompt
            System.out.print(BLUE_BOLD + "Please enter your name: " + RESET);
            name = input.nextLine(); // Read the user input

            // Validate non-empty or non-blank name (valid user input)
            if (name.trim().isEmpty()) {
                // Handle empty user input (User just pressed the "enter" key)
                if (name.isEmpty()) {
                    System.out.println(RED + "Invalid input! You pressed Enter without typing anything." + RESET);
                } // Handle blank-space only user input
                else {
                    System.out.println(RED + "Invalid input! Name cannot consist of only spaces." + RESET);
                }
            } else { // Only accept the valid user input
                validName = true; // Exit the loop
            }
        }

        // Stored the format username: remove all the spaces, and color it
        playerNames[0] = CYAN + name.trim() + RESET;
    }

    /**
     * Resets all game state variables for a new game round
     * @param playerSpins   Array tracking spin counts per player
     * @param playerCash    Array tracking cash amounts per player
     * @param whammiesCount Array tracking whammy hits per player
     * @param activePlayers Array tracking active player status
     * @param chipsCount    Array tracking collected chips per player
     * @param teaCount      Array tracking collected tea per player
     */
    public static void gameStateUpdates(int[] playerSpins, int[] playerCash, int[] whammiesCount, boolean[] activePlayers, int[] chipsCount, int[] teaCount) {

        // Reset last position trackers for user and AI
        userLastPos = -1;
        aiLastPos = -1;

        // Reset all player state arrays for both user and AI
        for(int i = 0; i < TOTAL_CONTESTANTS; i++) {
            playerSpins[i] = 0; // Reset player's spin count
            playerCash[i] = 0; // Reset player's cash accumulation
            whammiesCount[i] = 0; // Reset player's whammy counter
            activePlayers[i] = true; // Reactivate player for new round
            chipsCount[i] = 0; // Reset collected chips counter
            teaCount[i] = 0; // Reset collected tea counter
        }

        // Reset global spin tracking flags
        RECEIVED_SPINS[0] = false; // Reset user spin received status
        RECEIVED_SPINS[1] = false; // Reset AI spin received status
        userPassedAllSpins = false;  // Reset spin passing completion flag

    }

    /**
     * Manages a full round of quiz questions by displaying each question and processing player answers
     *
     * @param scan           Scanner for user input
     * @param random         Randomizer for answer (For AI use only)
     * @param questions      Array of question texts
     * @param optionA        Array of 'A' options
     * @param optionB        Array of 'B' options
     * @param optionC        Array of 'C' options
     * @param optionD        Array of 'D' options
     * @param correctAnswers Array of correct answer keys
     * @param playerSpins    Array to store spin results per question
     */
    public static void questionRounds(Scanner scan, Random random, String[] questions, String[] optionA, String[] optionB, String[] optionC,
                                      String[] optionD, String[] correctAnswers, int[] playerSpins) {

        // Display round header with colored formatting
        System.out.println(CYAN_BOLD + "\n--- QUESTION ROUND ---" + RESET);

        // Loop through all questions (up to MAX_QUESTIONS)
        for(int i = 0; i < MAX_QUESTIONS; i++) {
            // Display current question with options (without answer key)
            questionDisplay(i, questions, optionA, optionB, optionC, optionD, false);

            // Process player's answer and handle spin mechanics
            playerAnswers(scan, i, random, optionA, optionB, optionC, optionD, correctAnswers, playerSpins);
        }
    }

    /**
     * Displays a formatted question box with options (UI)
     * The box includes a header (either Sudden Death or question number), the question text, and four labeled options (A-D)
     * @param index       Current question index in the arrays
     * @param questions   Array containing all question texts
     * @param optionA     Array containing option A texts
     * @param optionB     Array containing option B texts
     * @param optionC     Array containing option C texts
     * @param optionD     Array containing option D texts
     * @param suddenDeath Flag indicating Sudden Death mode
     */
    public static void questionDisplay(int index, String[] questions, String[] optionA, String[] optionB, String[] optionC, String[] optionD,
                                       boolean suddenDeath) {

        // Determine header text based on conditions (normal / sudden death)
        String header;
        if (suddenDeath) {
            header = "SUDDEN DEATH QUESTION"; // Special header for sudden death
        } else {
            // Format regular question count header
            header = "Question " + (index+1) + " of " + MAX_QUESTIONS;
        }

        // Start printing formatted question box that contains the question and the options (UI)
        System.out.println(YELLOW_BOLD +
                "╔═══════════════════════════════════════════════════════════════════════════════════╗");
        System.out.printf("║ %-82s║%n", header);
        System.out.println("╟───────────────────────────────────────────────────────────────────────────────────╢");
        System.out.printf("║ " + RESET + WHITE_BOLD + "%-82s" + YELLOW_BOLD + "║%n", questions[index]);
        System.out.printf("║ %-82s║%n", "");
        System.out.printf("║ " + RESET + "A) %-79s" + YELLOW_BOLD + "║%n", optionA[index]);
        System.out.printf("║ " + RESET + "B) %-79s" + YELLOW_BOLD + "║%n", optionB[index]);
        System.out.printf("║ " + RESET + "C) %-79s" + YELLOW_BOLD + "║%n", optionC[index]);
        System.out.printf("║ " + RESET + "D) %-79s" + YELLOW_BOLD + "║%n", optionD[index]);
        System.out.println("╚═══════════════════════════════════════════════════════════════════════════════════╝" + RESET);
    }

    /**
     * Processes user and AI answers for every single question. Handles input validation, answer matching, spin updates, and displays results. This method contains these key operations:
     * 1. Prompts user for answer (accepts A-D, 1-4, or text input for guessing and matching with the options)
     * 2. Validates and matches user input to options
     * 3. Updates player spins based on correctness
     * 4. Simulates AI answer with random accuracy (10-100%)
     * 5. Updates AI spins and displays both results
     * 6. Reveals correct answer at the end
     *
     * @param scanner        Scanner for user input
     * @param questionIndex  Current question index in arrays
     * @param random         Random generator for AI behavior
     * @param optionA        Array of 'A' options
     * @param optionB        Array of 'B' options
     * @param optionC        Array of 'C' options
     * @param optionD        Array of 'D' options
     * @param correctAnswers Array of correct answers (letters)
     * @param playerSpins    Spin counts [player, AI] (updated in-place)
     */
    public static void playerAnswers(Scanner scanner, int questionIndex, Random random, String[] optionA, String[] optionB, String[] optionC, String[] optionD,
                                  String[] correctAnswers, int[] playerSpins) {

        // Initialize input tracking variables
        String rawInput;
        char userChoice;

        // Create current question options array
        String[] currentOptions = {optionA[questionIndex], optionB[questionIndex], optionC[questionIndex], optionD[questionIndex]};

        // Input validation do-while loop
        do {
            System.out.print(BLUE_BOLD + "Please enter your choice (1-4, A-D or answer text): " + RESET); // Prompt for a user input
            rawInput = scanner.nextLine().trim(); // Get user input
            userChoice = ' '; // Reset choice after each attempt

            if (rawInput.isEmpty()) { // Prompt the user again if the input is not valid
                System.out.println(RED + "Invalid input! Try again." + RESET);
            } else {

                try {
                        // Handle numeric input (only from 1-4)
                    if (rawInput.matches("[1-" + MAX_OPTIONS + "]")) {
                        int num = Integer.parseInt(rawInput);
                        userChoice = (char) ('A' + num - 1); // Convert 1 -> A, 2 -> B, etc.

                        // Handle letter input (A-D)
                    } else if (rawInput.length() == 1 && rawInput.toUpperCase().matches("[A-D]")) {
                        userChoice = rawInput.toUpperCase().charAt(0);

                        // Handle text input that needs matching
                    } else {
                        String lowerInput = rawInput.toLowerCase();
                        int[] matchedOptions = new int[MAX_OPTIONS];
                        int matchCount = 0;

                        // Matching strategy 1: Exact match (same value)
                        for (int i = 0; i < MAX_OPTIONS; i++) {
                            if (currentOptions[i].equalsIgnoreCase(rawInput)) {
                                matchedOptions[matchCount++] = i;
                            }
                        }

                        // Matching strategy 2: Prefix match
                        if (matchCount == 0) {
                            for (int i = 0; i < MAX_OPTIONS; i++) {
                                if (currentOptions[i].toLowerCase().startsWith(lowerInput)) {
                                    matchedOptions[matchCount++] = i;
                                }
                            }
                        }

                        // Matching strategy 3: Whole word match
                        if (matchCount == 0) {
                            String searchWord = lowerInput.trim();
                            for (int i = 0; i < MAX_OPTIONS; i++) {
                                String[] words = currentOptions[i].toLowerCase().split("\\s+");
                                for (String word : words) {
                                    if (word.equals(searchWord)) {
                                        matchedOptions[matchCount++] = i;
                                        break;
                                    }
                                }
                            }
                        }

                        // Matching strategy 4: Substring match
                        if (matchCount == 0) {
                            for (int i = 0; i < MAX_OPTIONS; i++) {
                                if (currentOptions[i].toLowerCase().contains(lowerInput)) {
                                    matchedOptions[matchCount++] = i;
                                }
                            }
                        }

                        // Handle matched options
                        if (matchCount > 0) {
                            for (int m = 0; m < matchCount; m++) {
                                int optionIndex = matchedOptions[m];
                                char optionChar = (char) ('A' + optionIndex);
                                String optionText = currentOptions[optionIndex];

                                // Confirm match with user
                                System.out.printf(WHITE_BOLD + "Well, do you mean %c) %s? (y/n)" + RESET + "%n", optionChar, optionText);

                                int attemptCount = 0;
                                boolean confirmed = false;
                                while (attemptCount < MAX_ATTEMPTS && !confirmed) { // Get valid user input within the number of max attempts
                                    String answer = scanner.nextLine().trim().toLowerCase();
                                    if (answer.equals("y") || answer.equals("yes")) {
                                        userChoice = optionChar;
                                        confirmed = true;
                                    } else if (answer.equals("n") || answer.equals("no")) {
                                        break; // try next available match
                                    } else {
                                        attemptCount++;
                                        if (attemptCount < MAX_ATTEMPTS) {
                                            System.out.print(RED + "Invalid response! (y/n): " + RESET);
                                        }
                                    }
                                }
                                if (confirmed) {
                                    break; // Exit the matching loop after the user confirmed one option from the question
                                }
                            }
                        }
                    }
                } catch (Exception _) {
                    // Suppress exceptions during input parsing
                }

                // When there is no valid matching option found
                if (userChoice == ' ') {
                    System.out.println(RED + "No matching option! Try again." + RESET);
                }
            }
        } while (userChoice == ' '); // Repeated until gets a valid user choice

        // Convert choice to index from 0 to 3 (from character choice A/B/C/D to numeric index 0/1/2/3)
        int chosenIndex;

        // A -> 0, B -> 1, etc.
        if (userChoice == 'A') {
            chosenIndex = 0; // Map 'A' to index 0
        } else if (userChoice == 'B') {
            chosenIndex = 1; // Map 'B' to index 1
        } else if (userChoice == 'C') {
            chosenIndex = 2; // Map 'C' to index 2
        } else {  // default case for 'D'
            chosenIndex = 3; // Map 'D' to index 3
        }

        // get the full text of chosen option using question index
        String chosenText;
        if (chosenIndex == 0) {
            chosenText = optionA[questionIndex]; // Get option A text
        } else if (chosenIndex == 1) {
            chosenText = optionB[questionIndex]; // Get option B text
        } else if (chosenIndex == 2) {
            chosenText = optionC[questionIndex]; // Get option C text
        } else { // default case for 'D'
            chosenText = optionD[questionIndex]; // Get option D text
        }

        // Calculate spin changes for the user
        int spinsBefore = playerSpins[0]; // Store current spin count

        // Check if user's choice matches correct answer (first character comparison)
        boolean isCorrect = (userChoice == correctAnswers[questionIndex].charAt(0));
        spinsUpdate(0, isCorrect, playerSpins); // Update user's spins
        int spinsGained = playerSpins[0] - spinsBefore; // Calculate spin difference
        String spinnerName;
        spinnerName = "YOU"; // The identifier for user

        // Display user's choice
        System.out.println("\nYou chose: " + BLUE + userChoice + ") " + chosenText + RESET);

        // Display user's result box based on correctness
        if (isCorrect) {
            // Green box for correct answer (with all the essential information in it) (UI)
            System.out.println(GREEN_BOLD + "╔════════════════════════════════════════════╗" + RESET);
            System.out.println(GREEN_BOLD + "║ CORRECT! ☺☺☺                             ║" + RESET);
            System.out.println(GREEN_BOLD + "╟────────────────────────────────────────────╢" + RESET);

            String line1 = String.format("%s RECEIVES +%d SPINS!", spinnerName, SPINS_CORRECT);
            String line2 = String.format("TOTAL SPINS: %d + %d = (%d)", spinsBefore, spinsGained, playerSpins[0]);

            System.out.printf(GREEN_BOLD + "║ %-42s ║%n" + RESET, line1);
            System.out.printf(GREEN_BOLD + "║ %-42s ║%n" + RESET, line2);

            System.out.println(GREEN_BOLD + "║                                            ║" + RESET);
            System.out.println(GREEN_BOLD + "║ ☆*:.｡. o(≧▽≦)o .｡.:*☆                     ║" + RESET);
            System.out.println(GREEN_BOLD + "╚════════════════════════════════════════════╝" + RESET);

        } else {
            // Red box for incorrect answer (with all the essential information in it) (UI)
            System.out.println(RED_BOLD + "╔════════════════════════════════════════════╗" + RESET);
            System.out.println(RED_BOLD + "║ WRONG! ! (◎_◎;)                            ║" + RESET);
            System.out.println(RED_BOLD + "╟────────────────────────────────────────────╢" + RESET);

            String line1 = String.format("%s RECEIVES +%d SPIN!", spinnerName, SPINS_WRONG);
            String line2 = String.format("TOTAL SPINS: %d + %d = (%d)", spinsBefore, spinsGained, playerSpins[0]);

            System.out.printf(RED_BOLD + "║ %-42s ║%n" + RESET, line1);
            System.out.printf(RED_BOLD + "║ %-42s ║%n" + RESET, line2);

            System.out.println(RED_BOLD + "║                                            ║" + RESET);
            System.out.println(RED_BOLD + "║ ☆*:.｡. o(≧▽≦)o .｡.:*☆                     ║" + RESET);
            System.out.println(RED_BOLD + "╚════════════════════════════════════════════╝" + RESET);
        }

        // Prepare for AI answer randomization and simulation
        char correctAnswerChar = correctAnswers[questionIndex].charAt(0);
        int correctAnswerIndex = correctAnswerChar - 'A'; // Convert char value to index (0-3)

        // Available probabilities (10% to 100% in 10% increments)
        int[] probabilities = {10, 20, 30, 40, 50, 60, 70, 80, 90, 100};
        // Randomly select a probability tier for this question
        int selectedProbability = probabilities[random.nextInt(probabilities.length)];

        // Determine if AI answers correctly based on selected probability
        boolean aiChoosesCorrect = random.nextDouble() < (selectedProbability / 100.0);

        int aiPick; // Will store AI's selection index
        if (aiChoosesCorrect) {
            aiPick = correctAnswerIndex; // AI chooses correctly
        } else {
            // AI chooses incorrectly - other random wrong answer from correct answer
            aiPick = (correctAnswerIndex + 1 + random.nextInt(3)) % 4;
        }

        char aiOption = "ABCD".charAt(aiPick); // Convert index (0-3) to letter (A-D)
        boolean aiCorrect = (aiPick == correctAnswerIndex); // Check AI's correctness

        // AI result display text
        String aiResultText;
        if (aiCorrect) {
            aiResultText = GREEN_BOLD + "CORRECT" + RESET; // Green for correct
        } else {
            aiResultText = RED_BOLD + "INCORRECT" + RESET; // Red for correct
        }

        // Get AI's chosen option text
        String aiText;
        if (aiPick == 0) {
            aiText = optionA[questionIndex];
        } else if (aiPick == 1) {
            aiText = optionB[questionIndex];
        } else if (aiPick == 2) {
            aiText = optionC[questionIndex];
        } else {
            aiText = optionD[questionIndex];
        }

        // Display AI's choice and result
        System.out.println(CYAN + "AI chose: " + aiOption + ") " + aiText + " - " + aiResultText);

        // Update AI's spin count
        spinsUpdate(1, aiCorrect, playerSpins);

        // Calculate AI's spin changes before and now
        int aiSpinsBefore = playerSpins[1]; // Store the value before update
        if (aiCorrect) {
            aiSpinsBefore -= SPINS_CORRECT; // Update for correct spin addition
        } else {
            aiSpinsBefore -= SPINS_WRONG; // Update for correct spin addition
        }

        int aiSpinsGained = playerSpins[1] - aiSpinsBefore; // Calculate the net change of spin amount

        String aiSpinnerName = "AI"; // Identifier for AI

        // Display AI's result box with all the essential information (UI)
        if (aiCorrect) {
            // Green box for correct AI answer
            System.out.println(GREEN_BOLD + "╔════════════════════════════════════════════╗" + RESET);
            System.out.println(GREEN_BOLD + "║ CORRECT! ☺☺☺                             ║" + RESET);
            System.out.println(GREEN_BOLD + "╟────────────────────────────────────────────╢" + RESET);

            String line1 = String.format("%s RECEIVES +%d SPINS!", aiSpinnerName, SPINS_CORRECT);
            String line2 = String.format("TOTAL SPINS: %d + %d = (%d)", aiSpinsBefore, aiSpinsGained, playerSpins[1]);

            System.out.printf(GREEN_BOLD + "║ %-42s ║%n" + RESET, line1);
            System.out.printf(GREEN_BOLD + "║ %-42s ║%n" + RESET, line2);

            System.out.println(GREEN_BOLD + "║                                            ║" + RESET);
            System.out.println(GREEN_BOLD + "║ PRESS \"ENTER\" TO CONTINUE…                 ║" + RESET);
            System.out.println(GREEN_BOLD + "║ ☆*:.｡. o(≧▽≦)o .｡.:*☆                     ║" + RESET);
            System.out.println(GREEN_BOLD + "╚════════════════════════════════════════════╝" + RESET);

        } else {
            // Red box for incorrect AI answer
            System.out.println(RED_BOLD + "╔════════════════════════════════════════════╗" + RESET);
            System.out.println(RED_BOLD + "║ WRONG! ! (◎_◎;)                            ║" + RESET);
            System.out.println(RED_BOLD + "╟────────────────────────────────────────────╢" + RESET);

            String line1 = String.format("%s RECEIVES +%d SPIN!", aiSpinnerName, SPINS_WRONG);
            String line2 = String.format("TOTAL SPINS: %d + %d = (%d)", aiSpinsBefore, aiSpinsGained, playerSpins[1]);

            System.out.printf(RED_BOLD + "║ %-42s ║%n" + RESET, line1);
            System.out.printf(RED_BOLD + "║ %-42s ║%n" + RESET, line2);

            System.out.println(RED_BOLD + "║                                            ║" + RESET);
            System.out.println(RED_BOLD + "║ PRESS \"ENTER\" TO CONTINUE…                 ║" + RESET);
            System.out.println(RED_BOLD + "║ ☆*:.｡. o(≧▽≦)o .｡.:*☆                     ║" + RESET);
            System.out.println(RED_BOLD + "╚════════════════════════════════════════════╝" + RESET);
        }
        scanner.nextLine(); // Pause for user to press Enter

        // Determine and display the correct option
        char correctLetter = correctAnswers[questionIndex].charAt(0);
        int correctIndex;
        if (correctLetter == 'A') {
            correctIndex = 0; // Map 'A' to index 0
        } else if (correctLetter == 'B') {
            correctIndex = 1; // Map 'B' to index 1
        } else if (correctLetter == 'C') {
            correctIndex = 2; // Map 'C' to index 2
        } else {
            correctIndex = 3; // Map 'D' to index 3
        }

        // get the correct option text
        String correctText;
        if (correctIndex == 0) {
            correctText = optionA[questionIndex];
        } else if (correctIndex == 1) {
            correctText = optionB[questionIndex];
        } else if (correctIndex == 2) {
            correctText = optionC[questionIndex];
        } else {
            correctText = optionD[questionIndex];
        }

        // Display correct answer in green
        System.out.println("\nCorrect answer: " + GREEN + correctLetter + ") " + correctText + RESET);
    }

    /**
     * Updates the spin count for a specified player based on answer correctness.
     *
     * @param player       The index (0-1) of the player in the playerSpins array
     * @param correct      Answer correctness indicator (true = correct, false = incorrect)
     * @param playerSpins  Array containing current spin counts for all players (modified in-place)
     */
    public static void spinsUpdate(int player, boolean correct, int[] playerSpins) {
        if (correct) {
            playerSpins[player] += SPINS_CORRECT; // Reward correct answer
        } else {
            playerSpins[player] += SPINS_WRONG; // Reward wrong answer
        }
    }

    /**
     * Determines which contestant (user or AI) starts the board round first by comparing their accumulated spins.
     * The contestant with fewer spins starts first. If spins are equal, a random selection is made.
     *
     * @param playerSpins An integer array containing spin counts for both contestants: index 0 represents the user's spins, index 1 represents the AI's spins.
     * @return The index of the starting contestant:
     *         0 (user) if they have fewer spins than AI,
     *         1 (AI) if they have more spins than user,
     *         or a randomly selected index (0 or 1) if spins are equal.
     */
    public static int determineStartingContestant(int[] playerSpins) {
        // User has fewer spins: user starts spinning first (index 0)
        if (playerSpins[0] < playerSpins[1]) {
            return 0;
        }
        // AI has fewer spins: AI starts spinning first (index 1)
        else if (playerSpins[0] > playerSpins[1]) {
            return 1;
        }
        // Spins are equal: randomly select starting contestant
        else {
            return new Random().nextInt(2); // Create a random to determine
        }
    }

    /**
     * This method processes the outcome of a contestant's spin on the gameboard. It:
     * 1. Updates the last position marker for visualization
     * 2. Displays spinning animation and reveals the prize
     * 3. Parses the prize components (money, spins, prizes, whammies)
     * 4. Updates player state (cash, spins, whammies, prizes)
     * 5. Handles special cases (Whammy consequences, spin transfers)
     * 6. Displays detailed results including prize breakdown and updated stats
     *
     * @param contestant    Player index (0 = user, 1 = AI)
     * @param index         Gameboard position landed on
     * @param gameboard     Array of gameboard prizes
     * @param playerNames   Player name array
     * @param playerCash    Player cash amounts (change during the game)
     * @param whammiesCount Whammy counters (change during the game)
     * @param chipsCount    Chip prize counters (change during the game)
     * @param teaCount      Bubble tea counters (change during the game)
     * @param playerSpins   Spin counters (change during the game)
     * @param input         Scanner for user interaction
     */
    public static void spinPrize(int contestant, int index, String[] gameboard, String[] playerNames, int[] playerCash, int[] whammiesCount, int[] chipsCount,
                                 int[] teaCount, int[] playerSpins, Scanner input) {

        // Reset last position markers for both user and AI
        userLastPos = -1;
        aiLastPos = -1;

        // Update last position for visualization for both user and AI
        if (contestant == 0) {
            userLastPos = index; // Set user's last position
        } else {
            aiLastPos = index; // Set AI's last position
        }

        // Determine spinner name (identity) for display
        String spinner;
        if (contestant == 0) {
            spinner = "YOU";
        } else {
            spinner = "AI";
        }

        // Interactive spin reveal sequence
        System.out.println(YELLOW_BOLD + "\nAfter stopping (" + spinner + "): Press 'ENTER' to see the spin result..." + RESET);
        input.nextLine(); // Pause for user confirmation

        //Temporarily highlight the landed position
        String original = gameboard[index];
        gameboard[index] = WHITE_BOLD + original + RESET; // Apply highlight
        gameboard(); // Show highlighted board
        gameboard[index] = original; // Revert highlight

        // Prize reveal prompt
        System.out.println(YELLOW_BOLD + "\nPress 'ENTER' to reveal the prize..." + RESET);
        input.nextLine(); // Prompts the user to press enter again

        // Initialize prize tracking variables
        boolean isWhammy = false;
        boolean doubled = false;
        boolean addedChip = false;
        boolean addedTea = false;
        int moneyBefore = playerCash[contestant];
        int moneyAdded = 0;

        // Split prize components (used to handle combined prizes e.g., "$500 + 1 SPIN")
        String[] components = original.split("\\+");

        // Process each prize component
        for (String s : components) {
            String component = s.trim();

            // Check all component type and update game state accordingly (make changes under different situations)
            if (component.contains("WHAMMY!")) {
                isWhammy = true;

            } else if (component.contains("DOUBLE")){
                doubled = true;
                playerCash[contestant] *= 2; // Double current cash amount

            } else if (component.contains("$")) {
                // Extract numeric value from money string (e.g., "$1,500" → 1500)
                String pure = component.replaceAll("[^0-9]", "");

                if (!pure.isEmpty()) {
                    int amount = Integer.parseInt(pure);
                    playerCash[contestant] += amount;
                    moneyAdded += amount;
                }
            } else if (component.contains("SPIN")) {
                playerSpins[contestant]++; // Award 1 extra spin

            } else if (component.contains("CHIPS")) {
                chipsCount[contestant]++; // Award 1 bag of chips prize
                addedChip = true;

            } else if (component.contains("BUBBLE TEA")) {
                teaCount[contestant]++; // Award 1 bubble tea prize
                addedTea = true;
            }
        }

        // ============ WHAMMY BOX ============
        if (isWhammy) { // When hits a whammy
            whammiesCount[contestant]++; // Increment the whammy counter

            // Reset all other progress (accumulation) on whammy hit
            playerCash[contestant] = 0;
            chipsCount[contestant] = 0;
            teaCount[contestant] = 0;

            // Special AI behavior: Transfer spins after hit 3 whammies
            if (contestant == 1 && whammiesCount[contestant] >= WHAMMIES_THRESHOLD && !userPassedAllSpins) {
                playerSpins[0] += playerSpins[1]; // Transfer AI's spins to user
                playerSpins[1] = 0;
                System.out.println(RED_BOLD + "\nAI has hit 3 Whammies! Therefore it chose to transfer all its remaining spins to you!" + RESET);
            }

            int remaining = MAX_WHAMMIES - whammiesCount[contestant]; // Calculate the remaining whammies until elimination

            // Display whammy consequence box (UI)
            System.out.println(RED_BOLD + "╔════════════════════════════════════════════╗");
            System.out.printf("║ %-41s ║%n", "W H A M M Y ! (◐‿◑)");
            System.out.println("╟────────────────────────────────────────────╢");
            System.out.printf("║ %-42s ║%n", "░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░");
            System.out.printf("║ %-42s ║%n", "");
            System.out.printf("║ %-42s ║%n", "!!! ALL PRIZES AND MONEY LOST !!!");
            System.out.printf("║ %-42s ║%n", "WHAMMIES REMAINING UNTIL ELIMINATION: " + remaining);
            System.out.printf("║ %-42s ║%n", "");
            System.out.printf("║ %-42s ║%n", "TOTAL MONEY: $0");
            System.out.printf("║ %-42s ║%n", "TOTAL PRIZES: NONE");
            System.out.printf("║ %-42s ║%n", "");
            System.out.println("╚════════════════════════════════════════════╝" + RESET);

            if (contestant == 0) {  // Only wait for input on human player's turn
                input.nextLine();  // Wait for actual ENTER press
            }

        }

        // ============ NON-WHAMMY PRIZE BOX ============

        if (!isWhammy) { // If the spin result is not whammy

            // Detailed prize result box with all the essential information (UI)
            System.out.println(GREEN_BOLD + "╔════════════════════════════════════════════════════════════════════════════════════════════════════╗" + RESET);
            System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET, "LANDED ON: " + original + " ᖰ⌯'▾'⌯ᖳ");
            System.out.println(GREEN_BOLD + "╟────────────────────────────────────────────────────────────────────────────────────────────────────╢" + RESET);
            System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET,
                    "░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░");
            System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET, "");

            // Special case: Double money calculation display
            if (doubled) {
                System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET, "MONEY DOUBLED!");
                System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET,
                        "TOTAL MONEY: $" + moneyBefore + " × 2 = $" + playerCash[contestant]);
            } else { // Normal case: just adding up (accumulation)
                System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET, "MONEY ADDED: $" + moneyAdded);
                System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET,
                        "TOTAL MONEY: $" + moneyBefore + " + $" + moneyAdded + " = $" + playerCash[contestant]);
            }

            System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET, "");

            // Prize display logic
            String prizeHeader = "PRIZE ADDED: ";
            if (!addedChip && !addedTea) {
                prizeHeader += "NONE";
            }
            System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET, prizeHeader);

            // Display accumulated prizes
            if (chipsCount[contestant] > 0) {
                System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET,
                        "TOTAL PRIZES: " + chipsCount[contestant] + " BAG OF CHIPS");
            }
            if (teaCount[contestant] > 0) {
                System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET,
                        teaCount[contestant] + " BUBBLE TEA");
            }
            if (chipsCount[contestant] == 0 && teaCount[contestant] == 0) {
                System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET, "TOTAL PRIZES: NONE");
            }

            System.out.printf(GREEN_BOLD + "║ %-98s ║%n" + RESET, "");
            System.out.println(GREEN_BOLD + "╚════════════════════════════════════════════════════════════════════════════════════════════════════╝" + RESET);

        }

        // ============ SPIN SUMMARY ============ Shows all the local variables that could be changed during this method (step)
        System.out.println(BLUE_BOLD + "\n--- " + RESET + BLUE_BOLD + playerNames[contestant] + RESET + BLUE_BOLD + " SPIN SUMMARY ---" + RESET);
        System.out.println(CYAN + "Total Cash: $" + playerCash[contestant] + RESET);
        System.out.println(CYAN + "Whammies: " + whammiesCount[contestant] + RESET);
        System.out.println(CYAN + "Chips Collected: " + chipsCount[contestant] + RESET);
        System.out.println(CYAN + "Bubble Teas: " + teaCount[contestant] + RESET);
        System.out.println(CYAN + "Spins Remaining: " + playerSpins[contestant] + RESET);

    }

    /**
     * Manages the transfer of spins from one contestant to another during gameplay. This method:
     * 1. Validates transfer conditions (receiver hasn't used previous spins, receiver isn't AI with 3+ whammies that had been transferred all its remaining spin to the user)
     * 2. Prevents invalid transfers (self-transfer, inactive receiver)
     * 3. Displays transfer interface with current spin counts
     * 4. Handles user confirmation input (A=confirm, B=cancel)
     * 5. Executes full spin transfer if confirmed
     * 6. Updates spin tracking flags (RECEIVED_SPINS and userPassedAllSpins)
     *
     * @param giver         Index of spin-giving contestant (0=user, 1=AI)
     * @param receiver      Index of spin-receiving contestant (0=user, 1=AI)
     * @param playerSpins   Array tracking spin counts per contestant
     * @param activePlayers Array indicating active contestant status
     * @param scan          Scanner for user input
     * @param playerNames   Array of contestant names for display
     * @param whammiesCount Array tracking whammy counts per contestant
     * @return true if spins were successfully transferred, false if transfer was canceled/blocked
     */

    public static boolean passSpins(int giver, int receiver, int[] playerSpins, boolean[] activePlayers, Scanner scan, String[] playerNames,
                                       int[] whammiesCount) {

        // Block transfer if receiver has received spins but hasn't used any
        if (RECEIVED_SPINS[receiver] && playerSpins[receiver] > 0) {
            System.out.println(RED + "Cannot transfer - recipient has received spins that haven't been used!" + RESET);
            return false;
        }

        // Block transfer if AI has 3 or more Whammies, and it had been transferred all its remaining spin to the user
        if (receiver == 1 && whammiesCount[1] >= 3) {
            System.out.println(RED + "AI has too many Whammies and cannot receive spins!" + RESET);
            return false;
        }

        // Prevent self-transferring
        if (receiver == giver) {
            System.out.println(RED + "Cannot transfer spins to yourself. Transfer aborted." + RESET);
            return false;
        }

        // Check receiver's status
        if (!activePlayers[receiver]) {
            System.out.println(RED + "Target contestant is inactive. Transfer canceled." + RESET);
            return false;
        }

        // Display transfer interface with all the critical information (UI)
        System.out.println(GREEN_BOLD + "╔════════════════════════════════════════════╗" + RESET);
        System.out.printf(GREEN_BOLD + "║ %-42s ║%n" + RESET, "SPIN TRANSFER PROCEDURE");
        System.out.println(GREEN_BOLD + "╟────────────────────────────────────────────╢" + RESET);
        System.out.printf(GREEN_BOLD + "║ " + CYAN + "%-35s SPINS: %-5d" + GREEN_BOLD + "      ║%n" + RESET,
                playerNames[giver], playerSpins[giver]);
        System.out.printf(GREEN_BOLD + "║ " + CYAN + "%-35s SPINS: %-5d" + GREEN_BOLD + "      ║%n" + RESET,
                playerNames[receiver], playerSpins[receiver]);
        System.out.println(GREEN_BOLD + "╟────────────────────────────────────────────╢" + RESET);
        System.out.printf(GREEN_BOLD + "║ %-42s ║%n" + RESET, "Transfer all spins?");
        System.out.printf(GREEN_BOLD + "║ %-42s ║%n" + RESET, "A) Confirm Transfer");
        System.out.printf(GREEN_BOLD + "║ %-42s ║%n" + RESET, "B) Cancel Operation");
        System.out.println(GREEN_BOLD + "╚════════════════════════════════════════════╝" + RESET);

        // Input validation loop
        boolean validInput = false;
        int attemptCount = 0;
        String choice = "";

        // Continue to prompt until gets the valid user input
        while (!validInput && attemptCount < MAX_ATTEMPTS) {
            try {
                System.out.print(GREEN_BOLD + "Selection (A/B): " + RESET);
                choice = scan.nextLine().trim().toUpperCase();

                if (choice.equals("A") || choice.equals("B")) {
                    validInput = true;
                } else {
                    System.out.println(RED_BOLD + "Invalid selection. Please use A or B." + RESET);
                    attemptCount++;
                }
            } catch (Exception e) {
                System.out.println(RED_BOLD + "Invalid input. Use letters A/B." + RESET);
                attemptCount++;
            }
        }

        // Process transfer confirmation
        if (validInput && choice.equals("A")) {
            int transferredAmount = playerSpins[giver];
            playerSpins[receiver] += transferredAmount;
            playerSpins[giver] = 0;

            // Display transfer confirmation, contains all the critical information (UI)
            System.out.println(GREEN_BOLD + "╔════════════════════════════════════════════╗" + RESET);
            System.out.printf(GREEN_BOLD + "║ %-42s ║%n" + RESET, "TRANSFER COMPLETE");
            System.out.println(GREEN_BOLD + "╟────────────────────────────────────────────╢" + RESET);
            System.out.printf(GREEN_BOLD + "║ " + CYAN + "%-20s : +%d SPINS" + GREEN_BOLD + "        ║%n" + RESET, playerNames[receiver], transferredAmount);
            System.out.printf(GREEN_BOLD + "║ " + CYAN + "%-20s REMAINING SPINS: %-5d" + GREEN_BOLD + "           ║%n" + RESET,
                    playerNames[giver], playerSpins[giver]);
            System.out.println(GREEN_BOLD + "╚════════════════════════════════════════════╝" + RESET);

            // Update spin tracking flags
            RECEIVED_SPINS[receiver] = true; // Mark receiver's spin status

            if (giver == 0) {  // Only set when user transfers to computer
                userPassedAllSpins = true;
            }
            return true;
        } else {
            // Display transfer cancellation
            System.out.println(RED_BOLD + "╔════════════════════════════════════════════╗" + RESET);
            System.out.printf(RED_BOLD + "║ %-42s ║%n" + RESET, "TRANSFER CANCELED");
            System.out.println(RED_BOLD + "╚════════════════════════════════════════════╝" + RESET);
            return false;
        }


    }

    /**
     * Displays a visual elimination screen when a player is eliminated after reaching the maximum allowed Whammies.
     * The screen features a bordered box with elimination information, player details, and instructions to continue.
     *
     * @param playerName The name of the eliminated player
     * @param whammies   The number of Whammies that caused elimination (will always be MAX_WHAMMIES or higher)
     */
    public static void eliminationScreen(String playerName, int whammies) {
        // Print the elimination box in bold red, contains all the critical information (UI)
        System.out.println(RED_BOLD + "╔══════════════════════════════════════════╗");
        System.out.printf( "║ %-42s ║%n", "OUCH! (｡ ́︿ ̀｡) ELIMINATED BY WHAMMIES!");
        System.out.println("╟──────────────────────────────────────────╢");
        System.out.printf( "║ %-40s ║%n", "░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░");
        System.out.printf( "║ %-40s ║%n", "");
        System.out.printf( "║ %-51s ║%n", playerName.toUpperCase() + " HITS " + whammies + " WHAMMIES");
        System.out.printf( "║ %-40s ║%n", "(X_X)");
        System.out.printf( "║ %-40s ║%n", "");
        System.out.printf( "║ %-40s ║%n", "Press \"ENTER\" to CONTINUE!");
        System.out.println("╚══════════════════════════════════════════╝" + RESET);
    }

    /**
     * Manages the main gameboard rounds where players take turns spinning the gameboard.
     * This method handles:
     * 1. Round initialization and determining starting player
     * 2. Turn management for both human and AI players
     * 3. Player elimination checks
     * 4. Post-game state evaluation
     * The game continues until:
     * - A player is eliminated (reaches MAX_WHAMMIES)
     * - Both players use all their spins
     *
     * @param scan          Scanner for user input
     * @param rand          Random number generator
     * @param gameboard     Array of gameboard prizes
     * @param playerNames   Player names array [user, AI]
     * @param playerSpins   Current spin counts [user, AI]
     * @param playerCash    Accumulated cash [user, AI]
     * @param whammiesCount Whammy hit counters [user, AI]
     * @param activePlayers Active status [user, AI]
     * @param chipsCount    Chip prize counters [user, AI]
     * @param teaCount      Bubble tea counters [user, AI]
     */
    public static void gameboardSpinning(Scanner scan, Random rand, String[] gameboard, String[] playerNames, int[] playerSpins, int[] playerCash, int[] whammiesCount,
                                       boolean[] activePlayers, int[] chipsCount, int[] teaCount) {

        // Announce board round start
        System.out.println(PURPLE + "\n--- BOARD ROUND ---" + RESET);
        gameboard(); // Display gameboard

        // Determine starting player (user=0, AI=1)
        int currentPlayer = determineStartingContestant(playerSpins);
        System.out.println("\n" + playerNames[currentPlayer] + " starts first!");

        // Continue rounds when at least one active player has spins remaining
        while ((activePlayers[0] && playerSpins[0] > 0) || (activePlayers[1] && playerSpins[1] > 0)) {

            // Process current player's turn if active and has spins
            if (activePlayers[currentPlayer] && playerSpins[currentPlayer] > 0) {
                if (currentPlayer == 0) {
                    handleHumanTurn(scan, rand, gameboard, playerNames, playerSpins, playerCash, whammiesCount, activePlayers, chipsCount, teaCount);
                } else {
                    computerTurns(rand, gameboard, playerNames, playerSpins, playerCash, whammiesCount, activePlayers, chipsCount, teaCount, scan);
                }
            }

            // Break loop if any player was eliminated during turn
            if (!activePlayers[0] || !activePlayers[1]) {
                break; // Immediate exit if any player eliminated
            }

            // Move to next player (0 -> 1 or 1 -> 0)
            currentPlayer = (currentPlayer + 1) % 2;

            // Skip inactive players or players with no spins
            if (!activePlayers[currentPlayer] || playerSpins[currentPlayer] <= 0) {
                currentPlayer = (currentPlayer + 1) % 2;
            }
        }

        // Evaluate and display post-game conditions
        postGameState(playerCash, activePlayers);
    }

    /**
     * Analyzes the post-game state after board rounds and displays appropriate outcome messages.
     * This method checks player elimination status and cash equality to determine which end-game message to display:
     * 1. Victory message if AI was eliminated
     * 2. Game over message if user was eliminated
     * 3. Sudden death initiation if both players are active but have equal cash
     *
     * @param playerCash    Array containing cash amounts [user, AI]
     * @param activePlayers Array indicating active status [user, AI]
     */
    public static void postGameState(int[] playerCash, boolean[] activePlayers) {

        // Check if AI (index 1) is eliminated
        if (!activePlayers[1]) {
            System.out.println(GREEN_BOLD + "\nVICTORY BY ELIMINATION!" + RESET);
        } // Check if user (index 0) is eliminated
        else if (!activePlayers[0]) {
            System.out.println(RED_BOLD + "\nGAME OVER - YOU'VE BEEN ELIMINATED!" + RESET);
        } // Check for cash tie between active players
        else if (playerCash[0] == playerCash[1]) {
            System.out.println(YELLOW_BOLD + "\nSUDDEN DEATH INITIATED!" + RESET);
        }
    }

    /**
     * Prompts the user to choose between passing spins to the AI or using their spin during their turn.
     * Validates input within MAX_ATTEMPTS tries, accepting both single-letter commands (P/U) and full words (pass/use).
     * Handles case insensitivity and provides error feedback for invalid inputs. Defaults to using spin after max failed attempts.
     *
     * @param scan Scanner object for reading user input
     * @return "P" if user chooses to pass spins, "U" if user chooses to use spin (default after max attempts)
     */
    public static String getValidChoice(Scanner scan) {
        int attempts = 0; // Track validation attempts
        while (attempts < MAX_ATTEMPTS) {
            // Prompt user with color-coded instructions
            System.out.print(BLUE_BOLD + "Pass spins or use? (P/U): " + RESET);
            // Normalize input: trim space and convert to lowercase
            String choice = scan.nextLine().trim().toLowerCase();

            // Process valid input options
            if (choice.equals("p") || choice.equals("pass")) {
                return "P"; // Return uppercase 'P' for pass
            } else if (choice.equals("u") || choice.equals("use")) {
                return "U"; // Return uppercase 'U' for use
            }

            // Invalid input handling
            System.out.println(RED + "Invalid input! Please enter 'P' for Pass or 'U' for Use." + RESET);
            attempts++; // Increment attempt counter
        }

        // Max attempts reached: default action
        System.out.println(RED + "Maximum attempts reached. Using spin." + RESET);
        return "U";  // Default to using spin
    }

    /**
     * Initiates and processes a spin transfer from the user (player 0) to the AI (player 1).
     * This method serves as a helper for the general passingSpins() method, specifically handling the user-to-AI transfer scenario.
     * It displays the transfer interface, validates conditions, and updates spin counts upon successful transfer.
     *
     * @param scan            Scanner object for user input during transfer confirmation
     * @param playerNames     Array containing formatted player names (index 0: user, 1: AI)
     * @param playerSpins     Array tracking current spin counts (modified during transfer)
     * @param activePlayers   Array tracking active player status (required for passingSpins)
     * @param whammiesCount   Array tracking whammy hits (prevents transfers to AI with 3+ whammies)
     * @return true if spins were successfully transferred, false if transfer was canceled or blocked
     */
    public static boolean handleSpinTransfer(Scanner scan, String[] playerNames, int[] playerSpins, boolean[] activePlayers, int[] whammiesCount) {
        // helps passingSpins() with fixed user -> AI parameters (0 -> 1)
        return passSpins(0, 1, playerSpins, activePlayers, scan, playerNames, whammiesCount);
    }

    /**
     * Executes the player's spin sequence including animation, spin deduction, prize selection, and processing.
     * This method handles the entire player spin process:
     * 1. Displays spinning animation and waits for user confirmation
     * 2. Deducts one spin from player's total
     * 3. Randomly selects a gameboard position
     * 4. Processes the prize at that position
     * 5. Resets spin transfer flag after using a spin
     *
     * @param scan          Scanner object for user input (used to pause during animation)
     * @param rand          Random number generator for selecting gameboard position
     * @param gameboard     Array containing prize elements on the gameboard
     * @param playerNames   Array of player names (index 0 = user)
     * @param playerSpins   Array tracking spin counts (index 0 = user's spins)
     * @param playerCash    Array tracking cash amounts (index 0 = user's cash)
     * @param whammiesCount Array tracking whammy hits (index 0 = user's whammies)
     * @param chipsCount    Array tracking collected chip prizes (index 0 = user's chips)
     * @param teaCount      Array tracking collected tea prizes (index 0 = user's tea)
     * @return              Always returns true to indicate successful spin execution
     */
    public static boolean executePlayerSpin(Scanner scan, Random rand, String[] gameboard, String[] playerNames, int[] playerSpins, int[] playerCash,
                                            int[] whammiesCount, int[] chipsCount, int[] teaCount) {

        // Display spinning animation and wait for user to press Enter
        spinAnimation(playerNames[0], playerSpins[0], scan);

        // Deduct one spin from player's total
        playerSpins[0]--;

        // Generate random gameboard position (0 to board size - 1)
        int spinResult = rand.nextInt(gameboard.length);

        // Process prize at selected position and update game state
        spinPrize(0, spinResult, gameboard, playerNames, playerCash, whammiesCount, chipsCount, teaCount, playerSpins, scan);

        // Reset transfer flag after using a spin
        RECEIVED_SPINS[0] = false;

        // Return true to indicate successful turn completion
        return true;
    }

    /**
     * Displays a spinning animation screen for the current player during the board round.
     * Shows player name, remaining spins, a visual spinning animation sequence, and waits for user input to "stop" the spin.
     *
     * @param playerName Name of the current player (human or AI) to display
     * @param spinsLeft  Number of spins remaining for the current player
     * @param scan       Scanner object to capture user input (Enter key press)
     */
    public static void spinAnimation(String playerName, int spinsLeft, Scanner scan) {

        // A box showing the spinning process and containing the critical information (UI)
        System.out.println(GREEN_BOLD + "╔════════════════════════════════════════════╗" + RESET);
        System.out.println(GREEN_BOLD + "║              " + YELLOW_BOLD + "PRESS YOUR LUCK" + GREEN_BOLD + "               ║" + RESET);
        System.out.println(GREEN_BOLD + "╟────────────────────────────────────────────╢" + RESET);
        System.out.printf(GREEN_BOLD + "║  " + RESET + "%-29.29s" + GREEN_BOLD + " | SPINS LEFT: " + RESET + CYAN_BOLD + "%,-6d" +
                GREEN_BOLD + "   ║%n" + RESET, playerName, spinsLeft);
        System.out.println(GREEN_BOLD + "║                                            ║" + RESET);
        System.out.println(GREEN_BOLD + "║  " + PURPLE + "SPINNING…" + GREEN_BOLD + "                                 ║" + RESET);
        System.out.println(GREEN_BOLD + "║                                            ║" + RESET);
        System.out.println(GREEN_BOLD + "║  [" + BLUE + "--" + GREEN_BOLD + "] -> [" + BLUE + "\\" + GREEN_BOLD + "] -> [" + BLUE + "|" + GREEN_BOLD + "] -> [" + BLUE + "/" + GREEN_BOLD + "] -> [" + BLUE + "--" + GREEN_BOLD + "]         ║" + RESET);
        System.out.println(GREEN_BOLD + "║                                            ║" + RESET);
        System.out.println(GREEN_BOLD + "║  Press " + RED_BOLD + "\"ENTER\"" + GREEN_BOLD + " to STOP SPINNING!           ║" + RESET);
        System.out.println(GREEN_BOLD + "╚════════════════════════════════════════════╝" + RESET);
        scan.nextLine();  // wait for user to press Enter to continue
    }

    /**
     * Executes a spin action for the computer contestant (AI) on the gameboard.
     * This method:
     * 1. Generates a random gameboard position for the spin outcome
     * 2. Decrements the computer's spin count
     * 3. Processes the spin result using the spinPrize() method to update game state
     *
     * @param rand         Random number generator for selecting gameboard position
     * @param gameboard    Array of gameboard elements/prizes
     * @param playerNames  Array containing player names [User, Computer]
     * @param playerSpins  Array tracking spin counts [User, Computer] (modified)
     * @param playerCash   Array tracking cash amounts [User, Computer] (modified)
     * @param whammiesCount Array tracking whammy hits [User, Computer] (modified)
     * @param chipsCount   Array tracking collected chips [User, Computer] (modified)
     * @param teaCount     Array tracking collected bubble tea [User, Computer] (modified)
     * @param scan         Scanner object for pausing during output (passed to spinPrize)
     */
    public static void computerSpinHandling(Random rand, String[] gameboard, String[] playerNames, int[] playerSpins, int[] playerCash, int[] whammiesCount,
                                           int[] chipsCount, int[] teaCount, Scanner scan) {

        // Generate random position on gameboard (0 to length - 1)
        int spinResult = rand.nextInt(gameboard.length);

        // Decrement computer's spin count (index 1 in arrays)
        playerSpins[1]--;

        // Process spin outcome and update game state
        spinPrize(1, spinResult, gameboard, playerNames, playerCash, whammiesCount, chipsCount, teaCount, playerSpins, scan);
    }

    /**
     * Manages the user's turn during the board round phase of the game. This method:
     * 1. Announces the player's turn and displays remaining spins
     * 2. If spins are available, prompts the player to either pass spins to AI or use a spin
     * 3. Processes the player's choice:
     *    - 'P' initiates spin transfer to AI
     *    - 'U' executes a spin on the gameboard
     * 4. Validates choices and ensures turn completion
     * 5. Checks player status for elimination after turn completion
     *
     * @param scan           Scanner for user input
     * @param rand           Random number generator for spin outcomes
     * @param gameboard      Array containing gameboard prizes
     * @param playerNames    Player names [user, AI]
     * @param playerSpins    Current spin counts [user, AI] (updated during turn)
     * @param playerCash     Current cash amounts [user, AI] (updated during turn)
     * @param whammiesCount  Whammy hit counters [user, AI] (updated during turn)
     * @param activePlayers  Player active status flags [user, AI] (updated if eliminated)
     * @param chipsCount     Chip prize counters [user, AI] (updated during spin)
     * @param teaCount       Bubble tea prize counters [user, AI] (updated during spin)
     */
    public static void handleHumanTurn(Scanner scan, Random rand, String[] gameboard, String[] playerNames, int[] playerSpins, int[] playerCash,
                                       int[] whammiesCount, boolean[] activePlayers, int[] chipsCount, int[] teaCount) {

        // Display turn header and remaining spins
        System.out.println(CYAN + "\n--- YOUR TURN ---" + RESET);
        System.out.println("Spins remaining: " + BLUE + playerSpins[0] + RESET);

        // Only proceed if player has available spins
        if (playerSpins[0] > 0) {
            boolean turnCompleted = false; // Controls turn completion

            // Process turn until valid action completes
            while (!turnCompleted) {
                // Get valid user input (Pass spins or Use spin)
                String choice = getValidChoice(scan);

                if (choice.equals("P")) {
                    // Attempt spin transfer to AI, set completion status based on result
                    turnCompleted = handleSpinTransfer(scan, playerNames, playerSpins, activePlayers, whammiesCount);
                } else {
                    // Execute a spin and mark turn as completed
                    turnCompleted = executePlayerSpin(scan, rand, gameboard, playerNames, playerSpins, playerCash, whammiesCount, chipsCount, teaCount);
                }
            }

            // Check if player hit elimination threshold (4 whammies)
            playerStatus(0, playerNames, whammiesCount, activePlayers, scan, playerSpins);
        }
    }

    /**
     * Handles the computer's turn during the board round phase. This method:
     * 1. Announces the computer's turn
     * 2. Executes a spin if the computer has remaining spins
     * 3. Resets the computer's spin transfer flag after spinning
     * 4. Checks if the computer has been eliminated due to excessive Whammies
     *
     * @param rand          Random number generator for spin outcomes
     * @param gameboard     Array containing game board prizes
     * @param playerNames   Player names [user, computer]
     * @param playerSpins   Current spin counts [user, computer]
     * @param playerCash    Accumulated cash [user, computer]
     * @param whammiesCount Whammy hit counters [user, computer]
     * @param activePlayers Active status flags [user, computer]
     * @param chipsCount    Chip prize counts [user, computer]
     * @param teaCount      Bubble tea prize counts [user, computer]
     * @param scan          Scanner for user input (used for pause prompts)
     */
    public static void computerTurns(Random rand, String[] gameboard, String[] playerNames, int[] playerSpins, int[] playerCash, int[] whammiesCount,
                                          boolean[] activePlayers, int[] chipsCount, int[] teaCount, Scanner scan) {

        // Announce computer's turn
        System.out.println(CYAN + "\n--- COMPUTER'S TURN ---" + RESET);

        // Check if computer has spins remaining
        if (playerSpins[1] > 0) {
            // Execute computer's spin
            computerSpinHandling(rand, gameboard, playerNames, playerSpins, playerCash, whammiesCount, chipsCount, teaCount, scan);
            // Reset transfer flag after computer uses a spin
            RECEIVED_SPINS[1] = false;
        }

        // Check if computer should be eliminated after spin
        playerStatus(1, playerNames, whammiesCount, activePlayers, scan, playerSpins);
    }

    /**
     * Checks if a player has been eliminated due to exceeding the maximum allowed Whammies.
     * If eliminated:
     *   - Marks player as inactive
     *   - Displays elimination screen
     *   - Transfers player's remaining spins to active opponent
     *   - Resets player's spins to zero
     *
     * @param playerIndex    Index of player to check (0 = user, 1 = AI)
     * @param playerNames    Array of player names for display purposes
     * @param whammiesCount  Array tracking whammy counts per player
     * @param activePlayers  Array tracking active status of players
     * @param scan           Scanner for user input acknowledgment
     * @param playerSpins    Array tracking current spin counts
     */
    public static void playerStatus(int playerIndex, String[] playerNames, int[] whammiesCount, boolean[] activePlayers, Scanner scan, int[] playerSpins) {

        // Check if player has reached elimination threshold (4 whammies)
        if (whammiesCount[playerIndex] >= MAX_WHAMMIES) {
            // Mark player as eliminated
            activePlayers[playerIndex] = false;

            // Display elimination screen with player's name and whammy count
            eliminationScreen(playerNames[playerIndex], whammiesCount[playerIndex]);
            scan.nextLine(); // Wait for user acknowledgment

            // Determine opponent index (0 -> 1 or 1 -> 0)
            int opponent = 1 - playerIndex;

            // Transfer spins if opponent is still active
            if (activePlayers[opponent]) {
                // Add eliminated player's spins to opponent
                playerSpins[opponent] += playerSpins[playerIndex];
                // Reset eliminated player's spins
                playerSpins[playerIndex] = 0;
            }
        }
    }

    /**
     * Conducts a sudden death round to determine a winner when the main game ends in a tie.
     * - Randomly selects one question from the question pool
     * - Both user and AI answer the same question
     * - If one contestant answers correctly and the other doesn't, they win
     * - If both answer correctly/incorrectly, recursively repeats until a winner is decided
     *
     * @param scan           Scanner for user input
     * @param rand           Random number generator
     * @param questions      Array of question texts
     * @param optionA        Array of 'A' options
     * @param optionB        Array of 'B' options
     * @param optionC        Array of 'C' options
     * @param optionD        Array of 'D' options
     * @param correctAnswers Array of correct answers (letters)
     * @return 0 if user wins, 1 if AI wins
     */
    public static int playSuddenDeathRound(Scanner scan, Random rand, String[] questions, String[] optionA, String[] optionB, String[] optionC,
                                       String[] optionD, String[] correctAnswers) {

        // Randomly select a question index for sudden death
        int questionIndex = rand.nextInt(questions.length);

        // Display question with sudden death header
        questionDisplay(questionIndex, questions, optionA, optionB, optionC, optionD, true);

        // Track results for user and AI
        boolean[] results = new boolean[2];

        // Get correct answer character
        char correctChar = correctAnswers[questionIndex].charAt(0);

        // Store current question options
        String[] currentOptions = {optionA[questionIndex], optionB[questionIndex], optionC[questionIndex], optionD[questionIndex]};

        // Process user input
        char userChoice = ' ';
        do {
            System.out.print(BLUE_BOLD + "Your answer (A-D/text): " + RESET);
            String rawInput = scan.nextLine().trim();

            if (rawInput.isEmpty()) {
                System.out.println(RED + "Invalid input! Try again." + RESET);

            } else {
                try {
                    // Handle numeric input (1-4)
                    if (rawInput.matches("[1-4]")) {
                        int num = Integer.parseInt(rawInput);
                        userChoice = (char) ('A' + num - 1);
                    } // Handle letter input (A-D)
                    else if (rawInput.length() == 1 && rawInput.toUpperCase().matches("[A-D]")) {
                        userChoice = rawInput.toUpperCase().charAt(0);
                    } // Handle text input (match to options)
                    else {
                        String lowerInput = rawInput.toLowerCase();
                        int[] matchedOptions = new int[MAX_OPTIONS];
                        int matchCount = 0;

                        // Strategy 1: Exact match
                        for (int i = 0; i < MAX_OPTIONS; i++) {
                            if (currentOptions[i].equalsIgnoreCase(rawInput)) {
                                matchedOptions[matchCount++] = i;
                            }
                        }

                        // Strategy 2: Prefix match
                        if (matchCount == 0) {
                            for (int i = 0; i < MAX_OPTIONS; i++) {
                                if (currentOptions[i].toLowerCase().startsWith(lowerInput)) {
                                    matchedOptions[matchCount++] = i;
                                }
                            }
                        }

                        // Strategy 3: Whole word match
                        if (matchCount == 0) {
                            String searchWord = lowerInput.trim();
                            for (int i = 0; i < MAX_OPTIONS; i++) {
                                String[] words = currentOptions[i].toLowerCase().split("\\s+");
                                for (String word : words) {
                                    if (word.equals(searchWord)) {
                                        matchedOptions[matchCount++] = i;
                                        break;
                                    }
                                }
                            }
                        }

                        // Strategy 4: Substring match
                        if (matchCount == 0) {
                            for (int i = 0; i < MAX_OPTIONS; i++) {
                                if (currentOptions[i].toLowerCase().contains(lowerInput)) {
                                    matchedOptions[matchCount++] = i;
                                }
                            }
                        }

                        // Confirm matches with user (getting the valid user input)
                        if (matchCount > 0) {
                            for (int m = 0; m < matchCount; m++) {
                                int optionIndex = matchedOptions[m];
                                char optionChar = (char) ('A' + optionIndex);
                                String optionText = currentOptions[optionIndex];

                                System.out.printf(WHITE_BOLD + "Well, do you mean %c) %s? (y/n)" + RESET + "%n",
                                        optionChar, optionText);

                                int attemptCount = 0;
                                boolean confirmed = false;
                                while (attemptCount < 4 && !confirmed) {
                                    String answer = scan.nextLine().trim().toLowerCase();
                                    if (answer.equals("y") || answer.equals("yes")) {
                                        userChoice = optionChar;
                                        confirmed = true;
                                    } else if (answer.equals("n") || answer.equals("no")) {
                                        break;
                                    } else {
                                        attemptCount++;
                                        if (attemptCount < 4) {
                                            System.out.print(RED + "Invalid response! (y/n): " + RESET);
                                        }
                                    }
                                }
                                if (confirmed) {
                                    break;
                                }
                            }
                        }
                    }
                } catch (Exception _) {
                    // Suppress parsing exceptions
                }

                // Re-prompt if no valid option matched
                if (userChoice == ' ') {
                    System.out.println(RED + "No matching option! Try again." + RESET);
                }
            }

        } while (userChoice == ' ');

        // Record user's result
        results[0] = (userChoice == correctChar);

        // Generate AI answer (random selection)
        int aiPick = rand.nextInt(MAX_OPTIONS);
        char aiChoice = "ABCD".charAt(aiPick);
        results[1] = (aiChoice == correctChar);

        // Display results
        System.out.println("\n" + BLUE_BOLD + "=== RESULTS ===" + RESET);
        String userStatus;
        if (results[0]) {
            userStatus = GREEN_BOLD + "CORRECT";
        } else {
            userStatus = RED_BOLD + "WRONG";
        }
        System.out.println("You chose: " + BLUE + userChoice + ") " + getOptionText(userChoice, currentOptions) + " - " + userStatus + RESET);

        // Get the option that AI chose
        String aiText;
        if (aiChoice == 'A') {
            aiText = optionA[questionIndex];
        } else if (aiChoice == 'B') {
            aiText = optionB[questionIndex];
        } else if (aiChoice == 'C') {
            aiText = optionC[questionIndex];
        } else {
            aiText = optionD[questionIndex];
        }

        String aiStatus;
        if (results[1]) {
            aiStatus = GREEN_BOLD + "CORRECT";
        } else {
            aiStatus = RED_BOLD + "WRONG";
        }
        System.out.println("AI chose: " + CYAN + aiChoice + ") " + aiText + " - " + aiStatus + RESET);

        // Determine winner
        if (results[0] && !results[1]) {
            return 0; // User wins
        }
        if (!results[0] && results[1]) {
            return 1; // AI wins
        }

        // Recursive call for tie
        return playSuddenDeathRound(scan, rand, questions, optionA, optionB, optionC, optionD, correctAnswers);

    }

    /**
     * Retrieves the text content of a multiple-choice option based on the letter identifier.
     * This method maps the choice character (A-D) to its corresponding text in the options array.
     * It's primarily used during sudden death rounds to display selected options.
     *
     * @param choice  The letter that represents the options in the questions (expects uppercase 'A','B','C', or 'D')
     * @param options Array that contains the text for all the options (index 0: A, 1: B, 2: C, 3: D)
     * @return The text content of the specified option, or "Unknown" if an invalid choice is provided
     */
    public static String getOptionText(char choice, String[] options) {
        // Return option A text when choice is 'A'
        if (choice == 'A') {
            return options[0];
        } // Return option B text when choice is 'B'
        else if (choice == 'B') {
            return options[1];
        } // Return option C text when choice is 'C'
        else if (choice == 'C') {
            return options[2];
        } // Return option D text when choice is 'D'
        else if (choice == 'D') {
            return options[3];
        } // Handle invalid/unsupported choices
        else {
            return "Unknown";
        }
    }

    /**
     * Determines the winner of the current game round by evaluating player states. This method:
     * 1. Checks for player elimination due to exceeding whammy limits (4 whammies) and declares the opponent winner
     * 2. Compares cash and prize totals if both players are active
     * 3. Triggers sudden death when:
     *    - One player has more cash but fewer prizes
     *    - Both players have identical cash and prizes
     * 4. Conducts sudden death via trivia question if needed
     * 5. Updates global win counters (playerWins/computerWins)
     * 6. Returns winner info and sudden death status
     *
     * @param playerCash      Cash amounts [user, AI]
     * @param whammiesCount   Whammy counts [user, AI]
     * @param playerNames     Formatted player names [user, AI]
     * @param chipsCount      Chip prizes collected [user, AI]
     * @param teaCount        Bubble tea prizes collected [user, AI]
     * @param input           Scanner for user input during sudden death
     * @param random          Random generator for question selection
     * @param questions       Array of trivia questions
     * @param optionA         Option A texts
     * @param optionB         Option B texts
     * @param optionC         Option C texts
     * @param optionD         Option D texts
     * @param correctAnswers  Correct answer keys
     * @param activePlayers   Active status flags [user, AI]
     * @return int[2] where:
     *         [0] = winner index (0=user, 1=AI)
     *         [1] = sudden death flag (1=occurred, 0=did not occur)
     */
    public static int[] declareWinner(int[] playerCash, int[] whammiesCount, String[] playerNames, int[] chipsCount, int[] teaCount, Scanner input,
                                      Random random, String[] questions, String[] optionA, String[] optionB, String[] optionC, String[] optionD,
                                      String[] correctAnswers, boolean[] activePlayers) {

        // Check elimination first
        if (!activePlayers[0]) { // User eliminated (4 whammies)
            winnerScreen(1, playerNames, playerCash[1], chipsCount[1], teaCount[1]);
            computerWins++; // Increment AI's total wins (Track AI victory)
            return new int[]{1, 0}; // Winner is AI (index 1), no sudden death (0) {AI wins, no sudden death}

        } else if (!activePlayers[1]) { // AI eliminated
            winnerScreen(0, playerNames, playerCash[0], chipsCount[0], teaCount[0]);
            playerWins++; // Increment User's total wins (Track user victory)
            return new int[]{0, 0}; // Winner is user (index 0), no sudden death (0) {User wins, no sudden death}
        }

        // Calculate final stats for comparison
        int userMoney = playerCash[0];
        int aiMoney = playerCash[1];
        int userPrizes = chipsCount[0] + teaCount[0]; // Total non-cash prizes (user)
        int aiPrizes = chipsCount[1] + teaCount[1]; // Total non-cash prizes (AI)

        // Display final scores
        System.out.println(YELLOW_BOLD + "\n=== FINAL SCORES ===" + RESET);
        System.out.printf(CYAN + "%s: $%,d (Whammies: %d) - Prizes: %d%n" + RESET, playerNames[0], userMoney, whammiesCount[0], userPrizes);
        System.out.printf(CYAN + "%s: $%,d (Whammies: %d) - Prizes: %d%n" + RESET, playerNames[1], aiMoney, whammiesCount[1], aiPrizes);

        // Determine winner or sudden death condition
        boolean suddenDeath = false;
        String reason;
        int winner = -1; // Initialize to invalid value

        if (userMoney > aiMoney) {
            if (userPrizes >= aiPrizes) {
                winner = 0; // User wins: More money + equal/more prizes
                String prizeText;
                if (userPrizes > aiPrizes) {
                    prizeText = "more";
                } else { // More money but fewer prizes
                    prizeText = "the same number of";
                }
                reason = String.format("%s has more money ($%,d vs $%,d) and %s prizes (%d vs %d).", playerNames[0], userMoney, aiMoney, prizeText, userPrizes, aiPrizes);
            } else {
                suddenDeath = true; // More money but fewer prizes
                reason = String.format("%s has more money ($%,d vs $%,d) but fewer prizes (%d vs %d). Sudden death!",
                        playerNames[0], userMoney, aiMoney, userPrizes, aiPrizes);
            }
        } else if (userMoney < aiMoney) {
            if (aiPrizes >= userPrizes) {
                winner = 1; // AI wins: More money + equal/more prizes
                String prizeText;
                if (aiPrizes > userPrizes) {
                    prizeText = "more";
                } else {
                    prizeText = "the same number of";
                }
                reason = String.format("%s has more money ($%,d vs $%,d) and %s prizes (%d vs %d).", playerNames[1], aiMoney, userMoney, prizeText, aiPrizes, userPrizes);
            } else {
                suddenDeath = true; // More money but fewer prizes
                reason = String.format("%s has more money ($%,d vs $%,d) but fewer prizes (%d vs %d). Sudden death!", playerNames[1], aiMoney, userMoney, aiPrizes, userPrizes);
            }
        } else { // Money equal
            if (userPrizes > aiPrizes) {
                winner = 0; // User wins: More prizes with tied money
                reason = String.format("Both have the same money ($%,d), but %s has more prizes (%d vs %d).", userMoney, playerNames[0], userPrizes, aiPrizes);
            } else if (userPrizes < aiPrizes) {
                winner = 1; // AI wins: More prizes with tied money
                reason = String.format("Both have the same money ($%,d), but %s has more prizes (%d vs %d).", userMoney, playerNames[1], aiPrizes, userPrizes);
            } else {
                suddenDeath = true; // Complete tie (money and prizes)
                reason = String.format("Both have the same money ($%,d) and prizes (%d). Sudden death!", userMoney, userPrizes);
            }
        }

        // Handle sudden death if triggered
        if (suddenDeath) {
            System.out.println(RED_BOLD + reason + RESET);
            winner = playSuddenDeathRound(input, random, questions, optionA, optionB, optionC, optionD, correctAnswers);
        } else {
            System.out.println(GREEN_BOLD + reason + RESET);
        }

        // Announce winner and update counters
        winnerScreen(winner, playerNames, playerCash[winner], chipsCount[winner], teaCount[winner]);

        // Update win counters based on result
        if (winner == 0) {
            playerWins++; // Increment user win counter
        } else {
            computerWins++; // Increment AI win counter
        }

        // Determine sudden death flag value (1 if occurred, 0 if not)
        int suddenDeathFlag;
        if (suddenDeath) {
            suddenDeathFlag = 1; // Indicating sudden death occurred
        } else {
            suddenDeathFlag = 0; // Indicating no sudden death
        }

        // Return winner information array:
        // [0] = winner index (0=user, 1=AI)
        // [1] = sudden death status flag (1=occurred, 0=did not occur)
        return new int[]{winner, suddenDeathFlag};
    }

    /**
     * Displays a formatted winner announcement screen with the winner's name, total money, and prize counts.
     * The output uses box-drawing characters to create a visually distinct celebration message that includes:
     * 1. A header declaring the winner
     * 2. The winner's total accumulated money
     * 3. The winner's collected prizes (chips and bubble tea)
     * 4. Decorative elements and closing message
     *
     * @param winnerIndex  Index of the winner in the playerNames array (0 = user, 1 = AI)
     * @param playerNames  Array containing formatted player names (with color codes)
     * @param money        Total money accumulated by the winner
     * @param chips        Number of chip prizes collected by the winner
     * @param tea          Number of bubble tea prizes collected by the winner
     */
    public static void winnerScreen(int winnerIndex, String[] playerNames, int money, int chips, int tea) {

        // Extract winner's name from array using winnerIndex
        String rawName = playerNames[winnerIndex];

        // Print the box of the final winner, contains all the critical information (UI)
        System.out.println(
                "╔═══════════════════════════════════════════════════════╗");
        System.out.printf("║ %-64s ║%n", "GAME OVER — " + rawName + " IS THE WINNER!!!");
        System.out.println("╟───────────────────────────────────────────────────────╢");
        System.out.println("║ ★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★★ ║");
        System.out.println("║                                                       ║");
        System.out.printf("║ %-64s ║%n", rawName + " WINS THE GAME WITH (TOTAL):");
        System.out.printf("║ MONEY: $%,-45d ║%n", money);  // +1 space
        System.out.printf("║ PRIZES: %d BAG(S) OF CHIPS + %d BUBBLE TEA(S)           ║%n", chips, tea);
        System.out.println("║                                                       ║");
        System.out.println("║ THANK YOU FOR PLAYING “PRESS YOUR LUCK”!!!            ║");
        System.out.println("║ ☆*:.｡. o(≧▽≦)o .｡.:*☆                                 ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
    }

}