package interesting;

import java.util.Random;
import java.util.Scanner;

public class GuessNumberGame {
    public static void main(String[] args) {
        Random rand = new Random();
        int number = rand.nextInt(100) + 1;
        Scanner scanner = new Scanner(System.in);
        int guess;
        do {
            System.out.print("Guess the number (between 1 and 100): ");
            guess = scanner.nextInt();
            if (guess < number) {
                System.out.println("Too small!");
            } else if (guess > number) {
                System.out.println("Too large!");
            }
        } while (guess != number);
        System.out.println("You guessed it!");
    }
}