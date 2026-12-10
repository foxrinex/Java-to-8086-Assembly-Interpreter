import java.util.Scanner;

public class Sample3 {

    static int calcScore(int base, int bonus) {
        int total = base + bonus;
        int rem = total % 5;
        if (rem == 0) {
            return total;
        } else {
            int adjusted = total - rem;
            return adjusted;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter char: ");
        char ch = sc.next().charAt(0);
        System.out.println();
        int code = ch - 32;
        System.out.print("Cast char: ");
        System.out.println((char) code);
        System.out.print("Enter n: ");
        int n = sc.nextInt();
        System.out.println();
        int[] scores = new int[5];
        char[] marks = new char[5];
        int idx = 0;
        for (int i = 0; i < 5; i++) {
            if (i == 1) {
                continue;
            }
            if (i == 4) {
                break;
            }
            int val = calcScore(n, i);
            scores[idx] = val;
            marks[idx] = 'A';
            idx = idx + 1;
        }
        int k = 0;
        while (k < idx) {
            int s = scores[k];
            char m = marks[k];
            System.out.print(s);
            System.out.print(' ');
            System.out.println(m);
            k = k + 1;
        }
        int half = n / 2;
        int twice = half * 2;
        System.out.print("Twice half: ");
        System.out.println(twice);
        sc.close();
    }
}
