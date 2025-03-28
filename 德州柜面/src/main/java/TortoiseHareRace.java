import java.util.Random;

public class TortoiseHareRace {
    public static void main(String[] args) {
        int harePos = 1;
        int tortoisePos = 1;
        Random numGenerator = new Random();

        while(harePos < 100 && tortoisePos < 100) {
            int hareMove = numGenerator.nextInt(10) + 1;
            int tortoiseMove = numGenerator.nextInt(10) + 1;

            if(hareMove >= 1 && hareMove <= 2) {
                harePos += 0;
            } else if(hareMove >= 3 && hareMove <= 4) {
                harePos += 9;
            } else if(hareMove == 5) {
                harePos -= 12;
            } else if(hareMove >= 6 && hareMove <= 8) {
                harePos += 1;
            } else {
                harePos -= 2;
            }

            if(tortoiseMove >= 1 && tortoiseMove <= 5) {
                tortoisePos += 3;
            } else if(tortoiseMove >= 6 && tortoiseMove <= 7) {
                tortoisePos -= 6;
            } else {
                tortoisePos += 1;
            }

            if(harePos < 1) {
                harePos = 1;
            }

            if(tortoisePos < 1) {
                tortoisePos = 1;
            }

            System.out.println("Tortoise: " + tortoisePos + "  " + "Hare: " + harePos);
        }

        if(harePos >= 100) {
            System.out.println("Hare wins!");
        } else {
            System.out.println("Tortoise wins!");
        }
    }
}