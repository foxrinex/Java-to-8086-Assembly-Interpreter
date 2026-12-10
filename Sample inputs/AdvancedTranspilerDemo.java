import java.util.Scanner;
import java.io.IOException;

public class AdvancedTranspilerDemo {

    static int applyBonus(int baseVal, int bonusRate) {
        int extra = baseVal / bonusRate;
        if (extra > 0) {
            return baseVal + extra;
        } else {
            return baseVal;
        }
    }

    static int scoreSummary(int rawScore, int multiplier) {
        int scaled = rawScore * multiplier;
        int boosted = applyBonus(scaled, 2);
        return boosted;
    }

    static void showStatusBanner(char gradeChar, int finalScore) {
        System.out.print("Grade: ");
        System.out.print(gradeChar);
        System.out.print(" | Score: ");
        System.out.println(finalScore);
    }

    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);

        int uninitInt;
        int count = 0;
        char uninitChar;
        char grade = 'B';
        char asciiChar = 67;

        int[] scores = new int[4];
        char[] flags = new char[4];

        System.out.print("Enter item count: ");
        int n = sc.nextInt();
        System.out.println();

        System.out.print("Enter mode char: ");
        char mode = sc.next().charAt(0);

        System.out.print("Enter key char: ");
        int rawKey = System.in.read();

        for (int i = 0; i < n; i++) {
            System.out.print("Score ");
            System.out.print(i);
            System.out.print(": ");
            int val = sc.nextInt();
            System.out.println();

            int rem = val % 10;
            scores[i] = val + rem;

            System.out.print("Flag ");
            System.out.print(i);
            System.out.print(": ");
            flags[i] = (char) System.in.read();

            if (scores[i] >= 50) {
                if (flags[i] == 'Y') {
                    scores[i]++;
                } else if (flags[i] == 'N') {
                    scores[i]--;
                } else {
                    int bonus = scores[i] / 5;
                    scores[i] = scores[i] + bonus;
                }
            } else {
                if (i == 0) {
                    ++scores[i];
                } else {
                    --scores[i];
                }
            }

            count++;
        }

        int idx = 0;
        int total = 0;

        while (idx < count) {
            if (idx == 2) {
                idx++;
                continue;
            }

            if (total > 200) {
                break;
            }

            int current = scores[idx];
            int adjusted = scoreSummary(current, 2);
            total = total + adjusted;

            for (int k = 0; k < 2; k++) {
                if (k == 1) {
                    System.out.print("  flag=");
                    System.out.print(flags[idx]);
                    System.out.print(" code=");
                    System.out.println((char) rawKey);
                }
            }

            idx++;
        }

        uninitInt = total - count;
        uninitChar = mode;

        System.out.println();
        System.out.print("Total: ");
        System.out.println(total);
        System.out.print("UninitInt: ");
        System.out.println(uninitInt);
        System.out.print("UninitChar: ");
        System.out.print(uninitChar);
        System.out.print(" / ");
        System.out.println(asciiChar);

        if (total >= 100) {
            grade = 'A';
        } else if (total >= 50) {
            grade = 'B';
        } else {
            grade = 'C';
        }

        showStatusBanner(grade, total);
        sc.close();
    }
}