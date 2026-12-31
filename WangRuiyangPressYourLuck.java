/*
 * Date: May30,2024
 * Name: Ruiyang Wang
 * Teacher: Mr.Chu
 * Description: <Press Your Luck game>  
 */
import java.util.Scanner;
import java.io.*;
public class WangRuiyangPressYourLuck {
	
	public static void main(String[] args) throws Exception{
		Scanner scan = new Scanner(System.in);
		String name;
		String[] questions = new String[12];  
		int randomNum, number;
		int[] answers = new int[12]; 
		// store correct answers in the "correct" array
		int[] correct = {1, 1, 2, 3, 1, 1, 3, 2, 1, 3, 2, 2};  
		
		// generate a number as amount and store it in "prize" variable
		int prize = (int)((Math.random()*50)+1)*40;  
		int doubleWage = 10000, Whammy = 0;
		// store wages in the "wages" array
		int[] wages = {Whammy, Whammy, Whammy, Whammy, prize, prize, prize, 3000, 500, 1750, 1500, doubleWage, 1400, 1200, 750, 
		1700, 1600, 1000};   
		// store content in each block of the board in the "money" array
		String[] money = {"   Whammy     ", "    Whammy ", "  Whammy   ", "   Whammy      ", "  prize     ", 
		"    prize  ", "   prize     ", " $3000 + 1spin   ", " $500 + 1spin   ", " $1750 + 1spin ", " $1500 + 1spin  ", "  double $$    ", 
		"    $1400       ", "   $1200       ", "    $750     ", "    $1700       ", "    $1600       ", "  $1000    "}; 
		int serialNum, num;
		// initialize user's and AI's amount, user's and AI's spin number
		int amount = 0, amount2 = 0, spins1 = 0, spins2 = 0;    
		int counter = 0, counter2 = 0, count = 0, count2 = 0;
		String reply = null;
		String change;
		boolean exit = false, quit = false, leave = false, same = false;
		int[] array = new int[4];
		
		while(true){
			System.out.println("Welcome to Press Your Luck game! Please enter your name:");
			name = scan.nextLine();
			System.out.println("Hello " + name + ", now let's start!");
			System.out.println();
			System.out.println("This is the question part, you need to answer 4 questions to earn the number of spins.");
			System.out.println("A correct answer is worth 3 spins while a wrong answer is worth 1 spin. Good luck!");
			
			// repeat the question round 4 times
			for(int i = 0; i < 4; i++) {
				// ensure picking different question each time
				System.out.println();
				randomNum = (int)(Math.random()*12)+1;
				while (true) {
					// check whether 3 questions are repeated by comparing with previous question
					for (int j = 0; j < i; j++) {
						//  if this question appears again
						if (array[j] == randomNum) {
							// change "same" as true
							same = true;
							// break out for loop
							break;
						}
					}
					// if this question did appear again
					if (same) {
						// generate a new number
						randomNum = (int)(Math.random()*12)+1;
						// initialize "same" again
						same = false;
					} 
					// this question does not recur, so store it in the "array" array
					else {
						array[i] = randomNum;
						// break out this loop if eligible
						break;
					}
				}
				// call printQuestion method to print out the question according to the number generated
				printQuestion(questions, randomNum);
				
				// prompt and get user's answer
				while(true) {
					System.out.println("Your answer(number):");
					// use try catch to ensure inputting number 1-3 only
					try {
						// input the answer
						answers[randomNum - 1] = scan.nextInt();
						// if answer is 1/2/3, then break out this loop
						if (answers[randomNum - 1]==1 || answers[randomNum - 1]==2 || answers[randomNum - 1]==3) {
							break;
						}
						// if the answer is an integer but not one of 1/2/3, then input again
						else {
							System.out.println("Invalid input, try again");
						}
					}catch (Exception e) {    // if the input is not int type then catch this input 
						System.out.println("Invalid input, try again");
						scan.nextLine();  // buffer
					}
				}
				
				// prompt and get User2's answer
				System.out.println("User2's answer(number):");
				number = (int)(Math.random()*3)+1;
				// buffer
				scan.nextLine();
				System.out.println(number);
				
				// user gets right and gains 3 spins
				if (answers[randomNum-1] == correct[randomNum-1]) {
					spins1 += 3;
				}
				// user gets wrong and only gains 1 spin
				else {
					spins1 += 1;
				}
				
				// AI gets correct and add 3 spins
				if (number == correct[randomNum-1]){
					spins2 += 3;
				}
				// AI gets wrong and only adds 1 spin
				else {
					spins2 += 1;
				}
				// output the correct answer for each question
				System.out.println("The correct answer is " + correct[randomNum-1]);
			}
			System.out.println();
			System.out.println("In total," + name + " has " + spins1 + " spins, " + "user2 has " + spins2 + " spins.");
			System.out.println();
			System.out.println("OK! That's it for the question round. Let's spinning the board!");
			System.out.println("-------------------------------------------------------------------");
			
			System.out.println();
			// board playing round
			System.out.println("This is what our board looks like:");
			// call visual method to print out the board
			visual(money);
			System.out.println();
			while (true) {
				System.out.println("It is your turn:");
				
				// generate a number to find the corresponding question for user
				serialNum = (int)(Math.random()*18)+1;
				
				// if user draws wages 3000/500/1750/1500, he can get an extra spin
				if (wages[serialNum - 1] == 3000 || wages[serialNum - 1] == 500 || wages[serialNum - 1] == 1750 || wages[serialNum - 1] == 1500) {
					// call board method for user to draw the wages with 1 extra spin
					amount = board(counter, spins1, serialNum, wages, amount, money);
					// user's spin number is added 1
					spins1++;
				}
				// if user draws "Whammy"
				else if (wages[serialNum - 1] == 0) {
					//create "change" variable to store the original value in the "money" array 
					change = money[serialNum - 1];
					// add "*" in the corresponding "money" array
					money[serialNum - 1] = "*" + money[serialNum - 1];
					// a modified board printed out
					visual(money);
					// restore the original board
					money[serialNum - 1] = change;
					System.out.println("Oops, you meet a Whammy.");
					// amount reset
					amount = 0;
					// count how many times user meets Whammy
					count++;
					System.out.println("You get money " + amount);
				}
				// if user draws wages only
				else {
					// call playBoard method for user to draw common wages
					amount = playBoard(counter, spins1, serialNum, wages, prize, doubleWage, amount, money);
				}
				// after each draw, user's spin number is deducted 1
				spins1--;
				System.out.println();
				// tell user how many spins left
				System.out.println(spins1 + " left");
				System.out.println("-----------------------------------------------------------------------");
				System.out.println();
				System.out.println("It is user2's turn:");
				
				// generate a number to find the corresponding question for AI
				serialNum = (int)(Math.random()*18)+1;
				
				// if AI draws wages 3000/500/1750/1500, it can get an extra spin
				if (wages[serialNum - 1] == 3000 || wages[serialNum - 1] == 500 || wages[serialNum - 1] == 1750 || wages[serialNum - 1] == 1500) {
					// call board2 method for user to draw the wages with 1 extra spin
					amount2 = board2(counter2, spins2, serialNum, wages, amount2, money);
					// AI's spin number is added 1
					spins2++;
				}
				// if AI draws "Whammy"
				else if (wages[serialNum - 1] == 0) {
					//create "change" variable to store the original value in the "money" array 
					change = money[serialNum - 1];
					// add "*" in the corresponding "money" array
					money[serialNum - 1] = "*" + money[serialNum - 1];
					// a modified board printed out
					visual(money);
					// restore the original board
					money[serialNum - 1] = change;
					System.out.println("Oops, you meet a Whammy.");
					// amount reset
					amount2 = 0;
					// count how many times user meets Whammy
					count2++;
					System.out.println("User2 gets money " + amount2);
				}
				// if AI draws wages only
				else {
					// call playBoard2 method for AI to draw the common wages
					amount2 = playBoard2(counter2, spins2, serialNum, wages, prize, doubleWage, amount2, money);
				}
				// AI's spin number is deducted 1 after each draw
				spins2--;
				System.out.println();
				// show how many spins left of AI
				System.out.println(spins2 + " left");
				System.out.println("------------------------------------------------------------------------------");	
				
				// break out if user's actual spin number equals original spin number
				if (counter == spins1) {
					break;
				}
				// break out if AI's actual spins number equals original spin number
				if (counter2 == spins2) {
					break;
				}
				
				// remind user that he has met Whammy 3 times
				if (count == 3) {
					System.out.println("You have met Whammy 3 times, do you want to take a risk?");
				}
				// break out if user meets Whammy 4 times
				if (count == 4) {
					System.out.println("Bye " + name + ", you have met Whammy 4 times.");
					break;
				} 
				
				// AI decides whether it would continue to spin board or quit the game
				if (count2 == 3) {
					num = (int)(Math.random()*2)+1;
					// if num = 1, AI continues spinning the board
					if (num == 1) {
						System.out.println("User2 decides to continue spinning board.");
					}
					// if num = 2, AI does not spin any more
					else {
						System.out.println("User2 has met Whammy 3 times and gives up spinning.");
						break;
					}
				}
				
				// break out if AI meets Whammy 4 times
				if (count2 == 4) {
					System.out.println("Bye user2, you have met Whammy 4 times. ");
					break;
				}
				
				// keep asking whether user wants to continue the game if there is an invalid input
				while (true) {
					System.out.println("Would you like to continue the game(y/n):");
					reply = scan.nextLine();
					// if reply is "y" then continue the board game
					if (reply.equalsIgnoreCase("y")) {
						System.out.println("Let's continue!");
						System.out.println();
						break;
					}
					// if reply is "n" then break out the loop
					else if (reply.equalsIgnoreCase("n")) {
						System.out.println("You have money " + amount);
						exit = true;
						break;
					}
					// while true is keeping used until user inputs right character
					else {
						System.out.println("Invalid input. Please try again.");
					}
				}
				// break out the entire loop
				if (exit == true) {
					break;
				}
			}
			
			// if more spins1 left then keep spinning until running out of it
			if ((spins1 != 0 && reply.equalsIgnoreCase("y")) || (count2 == 4 && count != 4)) {
				System.out.println("You have " + spins1 + " spin(s) left.");
				// if user's spin number is greater than 0
				while (spins1 > 0){
					while (true) {
						// first, ask user if he wants to use his rest of spin(s)
						System.out.println("Would you like to continue the game(y/n):");
						reply = scan.nextLine();
						// if reply is "y" then continue the board game using rest of spin(s)
						if (reply.equalsIgnoreCase("y")) {
							System.out.println("Let's continue!");
							break;
						}
						// if reply is "n" then break out all the loop
						else if (reply.equalsIgnoreCase("n")) {
							System.out.println("You have money " + amount);
							quit = true;
							break;
						}
						// while true is keeping used until user inputs right character
						else {
							System.out.println("Invalid input. Please try again.");
						}	
					}
					// break out the outer loop to show user does not want to use his rest of spin(s) any more
					if (quit == true) {
						break;
					}
					
					// generate a new number to find the corresponding question for user
					serialNum = (int)(Math.random()*18)+1;
					
					if (wages[serialNum - 1] == 3000 || wages[serialNum - 1] == 500 || wages[serialNum - 1] == 1750 || wages[serialNum - 1] == 1500) {
						amount = board(counter, spins1, serialNum, wages, amount, money);
						spins1++;
					}
					
					else if (wages[serialNum - 1] == 0) {
						//create "change" variable to store the original value in the "money" array 
						change = money[serialNum - 1];
						// add "*" in the corresponding "money" array
						money[serialNum - 1] = "*" + money[serialNum - 1];
						// a modified board printed out
						visual(money);
						// restore the original board
						money[serialNum - 1] = change;
						System.out.println("Oops, you meet a Whammy.");
						// amount reset
						amount = 0;
						// count how many times user meets Whammy
						count++;
						System.out.println("You get money " + amount);
					}
					
					else {
						amount = playBoard(counter, spins1, serialNum, wages, prize, doubleWage, amount, money);
					}
					
					spins1--;
					System.out.println();
					System.out.println(spins1 + " spin(s) left");
					System.out.println("-----------------------------------------------------------------------");
					
					// remind user that he has met Whammy 3 times
					if (count == 3) {
						System.out.println("You have met Whammy 3 times, do you want to take a risk?");
					}
					
					// break out if user meets Whammy 4 times		
					if (count == 4) {
						System.out.println("Bye " + name + ", you have met Whammy 4 times.");
						break;
					} 
				}
			}
			// if more spins2 left then keep spinning until running out of it
			else if (spins2 != 0 || (count == 4 && count2 != 4)) {
				System.out.println();
				System.out.println("User2 has " + spins2 + " spin(s) left.");
				// if AI's spin number is greater than 0
				while (spins2 > 0){
					// generate a new number to find the corresponding question for AI
					serialNum = (int)(Math.random()*18)+1;
					
					if (wages[serialNum - 1] == 3000 || wages[serialNum - 1] == 500 || wages[serialNum - 1] == 1750 || wages[serialNum - 1] == 1500) {
						amount2 = board2(counter2, spins2, serialNum, wages, amount2, money);
						spins2++;
					}
					
					else if (wages[serialNum - 1] == 0) {
						//create "change" variable to store the original value in the "money" array 
						change = money[serialNum - 1];
						// add "*" in the corresponding "money" array
						money[serialNum - 1] = "*" + money[serialNum - 1];
						// a modified board printed out
						visual(money);
						// restore the original board
						money[serialNum - 1] = change;
						System.out.println("Oops, you meet a Whammy.");
						// AI's amount reset
						amount2 = 0;
						// count how many times AI meets Whammy
						count2++;
						System.out.println("User2 gets money " + amount2);
					}
					
					else {
						// call playBoard2 method
						amount2 = playBoard2(counter2, spins2, serialNum, wages, prize, doubleWage, amount2, money);
					}
					// AI's spin number is reduced 1 after each spin
					spins2--;
					// test the number of spins left
					System.out.println();
					System.out.println(spins2 + " spin(s) left");
					System.out.println("------------------------------------------------------------------------------");
					
					// prompt AI to make a decision whether keep on spinning (AI's intelligent logic)
					if (count2 == 3) {
						num = (int)(Math.random()*2)+1;
						// if num = 1, AI continues spinning
						if (num == 1) {
							System.out.println("User2 has met Whammy 3 times and decides to continue spinning board.");
						}
						// if num = 2, AI gives up spinning
						else {
							System.out.println("User2 has met Whammy 3 times and gives up spinning.");
							break;
						}
					}
					
					// break out if AI met Whammy 4 times
					if (count2 == 4) {
						System.out.println("Bye user2, you have met Whammy 4 times. ");
					}
				}
			}
			else {
				System.out.println();
			}
		    // System.out.println(spins1);
            // System.out.println(spins2);
			
			System.out.println();
			System.out.println("In total, " + name + " has $" + amount + ", and User2 has $" + amount2 + ".");
			
			// check who wins
			// if user's amount is greater than AI's
			if (amount > amount2) {
				System.out.println("Congratulations! " + name + " is the winner!");
			}
			// if amounts are equal
			else if (amount == amount2) {
				System.out.println("OK, it is a draw.");
			}
			// if user's amount is less
			else {
				System.out.println("User2 is the winner!");
			}
			
			// reset the amounts and count
			amount = 0; amount2 = 0; count = 0; count2 = 0;
			
			// ask if user wants to play again
			while(true) {
				System.out.println();
				System.out.println("Do you wanna play it again(y/n): ");
				String play = scan.nextLine();
				// repeat this whole game
				if (play.equalsIgnoreCase("y")) {
					System.out.println("Let's play again!");
					System.out.println();
					break;
				}
				// leave the game
				else if (play.equalsIgnoreCase("n")){
					System.out.println("Thank you for your participation, bye!");
					leave = true;
					break;
				}
				// while true is keeping used until user inputs right character
				else {
					System.out.println("Invalid input, try again");
				}
			}
			// aim to break the outer loop
			if (leave == true) {
				break;
			}
		}
		// close input scanner
		scan.close();
	}
	
	// board method for user drawing money with 1 spin added
	public static int board (int counter, int spins1, int serialNum, int[] wages, int amount, String[] money) {
		String change;
		// count the user's actual spin number and it should be smaller than original one
		if (counter < spins1) {
			// if user draws the wage $3000 and 1 spin
			if (wages[serialNum - 1] == 3000) {
				// "change" variable to store the original value in the "money" array
				change = money[serialNum - 1]; 
				// add "*" in the corresponding "money" array
				money[7] = "*" + money[7];
				// print out the modified board
				visual(money);
				// restore the original board
				money[serialNum - 1] = change;
				System.out.println("Stop at Big Bucks! $3000 and 1 spin!");
				// user's amount is added $3000
				amount = amount + 3000;	
			}
			// if user draws the wage $500 and 1 spin
			else if (wages[serialNum - 1] == 500) {
				change = money[serialNum - 1];
				money[8] = "*" + money[8];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("Stop at $500 and 1 spin!");
				// user's amount is added $500
				amount = amount + 500;
			}
			// if user draws the wage $1500 and 1 spin
			else if (wages[serialNum - 1] == 1500) {
				change = money[serialNum - 1];
				money[10] = "*" + money[10];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("Stop at $1500 and 1 spin!");
				// user's amount is added $1500
				amount = amount + 1500;
			}
			// if user draws the wage $1750 and 1 spin
			else if (wages[serialNum - 1] == 1750) {
				change = money[serialNum - 1];
				money[9] = "*" + money[9];
				visual(money);
				System.out.println();
				money[serialNum - 1] = change;
				System.out.println("Stop at $1750 and 1 spin!");
				// user's amount is added $1750
				amount = amount + 1750;
			}
		}
		// counter is added 1 after each spinning
		counter++;
		// output user's current amount
		System.out.println("You have money " + amount);
		// return user's amount to main method
		return amount;
	}
	
	// board2 method for AI drawing money with 1 spin added
	public static int board2 (int counter2, int spins2, int serialNum, int[] wages, int amount2, String[] money) {
		String change;
		// count the AI's actual spin number and it should be smaller than original one
		if (counter2 < spins2) {
			// if AI draws the wage $3000 and 1 spin
			if (wages[serialNum - 1] == 3000) {
				change = money[serialNum - 1]; 
				money[7] = "*" + money[7];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("Stop at Big Bucks! $3000 and 1 spin!");
				// AI's amount is added $3000
				amount2 = amount2 + 3000;	
			}
			// if AI draws the wage $500 and 1 spin
			else if (wages[serialNum - 1] == 500) {
				change = money[serialNum - 1];
				money[8] = "*" + money[8];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("Stop at $500 and 1 spin!");
				// AI's amount is added $500
				amount2 = amount2 + 500;
			}
			// if AI draws the wage $1500 and 1 spin
			else if (wages[serialNum - 1] == 1500) {
				change = money[serialNum - 1];
				money[10] = "*" + money[10];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("Stop at $1500 and 1 spin!");
				// AI's amount is added $1500
				amount2 = amount2 + 1500;
			}
			// if AI draws the wage $1750 and 1 spin
			else if (wages[serialNum - 1] == 1750) {
				change = money[serialNum - 1];
				money[9] = "*" + money[9];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("Stop at $1750 and 1 spin!");
				// AI's amount is added $1750
				amount2 = amount2 + 1750;
			}
		}
		// counter2 is added after one spinning
		counter2++;
		// output AI's current amount
		System.out.println("User2 has money " + amount2);
		// return AI's amount to main method
		return amount2;
	}
	
	// playBoard method for user drawing money only
	public static int playBoard (int counter, int spins1, int serialNum, int[] wages, int prize, int doubleWage, int amount, String[] money) {
		String change;
		if (counter < spins1) {
			// if user draws the doubleWage
			if (wages[serialNum - 1] == doubleWage) {
				change = money[serialNum - 1];
				money[11] = "*" + money[11];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("You have your money doubled!");
				// user's current amount is doubled
				amount = amount * 2;
			}
			// if user draws the prize
			else if (wages[serialNum - 1] == prize) {
				change = money[serialNum - 1];
				money[serialNum - 1] = "*" + money[serialNum - 1];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("Stop at a prize worth $" + prize + "!");
				// user's amount is added "prize"
				amount = amount + prize;
			}
			// if user draws the number wage
			else {
				change = money[serialNum - 1];
				money[serialNum - 1] = "*" + money[serialNum - 1];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("Stop at " + wages[serialNum - 1]);
				// user's amount is added with the serialNum corresponding wage in wage array
				amount = amount + wages[serialNum - 1];	
			}
		}
		counter++;
		
		System.out.println("You have money " + amount);
		// return user's current amount
		return amount;
	}
	
	// playBoard2 method for AI drawing money only
	public static int playBoard2(int counter2, int spins2, int serialNum, int[] wages, int prize, int doubleWage, int amount2, String[] money) {
		String change;
		if (counter2 < spins2) {
			// if AI draws the doubleWage
			if (wages[serialNum - 1] == doubleWage) {
				change = money[serialNum - 1];
				money[11] = "*" + money[11];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("You have your money doubled!");
				// AI's current amount is doubled
				amount2 = amount2 * 2;
			}
			// if AI draws the prize
			else if (wages[serialNum - 1] == prize) {
				change = money[serialNum - 1];
				money[serialNum - 1] = "*" + money[serialNum - 1];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("Stop at a prize worth $" + prize + "!");
				// AI's amount is added "prize"
				amount2 = amount2 + prize;
			}
			// if AI draws the number wage
			else {
				change = money[serialNum - 1];
				money[serialNum - 1] = "*" + money[serialNum - 1];
				visual(money);
				money[serialNum - 1] = change;
				System.out.println("Stop at " + wages[serialNum - 1]);
				// AI's amount is added with the serialNum corresponding wage in wage array
				amount2 = amount2 + wages[serialNum - 1];	
			}
		}
		counter2++;
		
		System.out.println("User2 has money " + amount2);
		// return AI's current amount 
		return amount2;
	}
	
	// visual method for showing the appearance of board
	public static void visual(String[] money) {
		System.out.println("|-------------|--------------|--------------|--------------|-------------|------------|");
		System.out.println(money[12] + money[13] + money[0] + money[7] + money[4] + money[8]);
		System.out.println("|-------------|--------------|--------------|--------------|-------------|------------|");
		System.out.println(money[1] + "                                Press                          " + money[14]);
		System.out.println("|-------------|----------------------------------------------------------|------------|");
		System.out.println(money[5] + "                                Your                           " + money[15]);
		System.out.println("|-------------|----------------------------------------------------------|------------|");
		System.out.println(money[9] + "                            Luck                            " + money[2]);
		System.out.println("|-------------|--------------|--------------|--------------|-------------|------------|");
		System.out.println(money[10] + money[3] + money[16] + money[11] + money[17] + money[6]);
		System.out.println("|-------------|--------------|--------------|--------------|-------------|------------|");
	}
	
	// printQuestion method for reading out the question from question outFile 
	public static void printQuestion(String[] questions, int randomNum) throws Exception{
		File File = new File("outFile.txt");
        Scanner sc = new Scanner(File);
        
        // initialize and count the number of questions
        int counter = 0;
        while(sc.hasNextLine()) {
        	// read the line
        	sc.nextLine();
        	// update the number of questions
        	counter++;
        }
        sc.close();
        
        // initialize the “question” array which includes “counter” questions
        questions = new String[counter];
        // re-open the file to read the questions
        sc = new Scanner(File);
        
        // use for loop to store the questions in the question array
        for (int i = 0; i < questions.length; i++){
            questions[i] = sc.nextLine();
        }
        // output the question
        System.out.println(questions[randomNum-1]);
        // close scanner
        sc.close();  
	}
}
