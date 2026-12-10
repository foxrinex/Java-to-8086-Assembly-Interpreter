import java.util.Scanner;

public class Sample4 {
    static int stepScore(int val, int modBase) {
        int rem = val % modBase;
        if (rem == 0) {
            int boosted = val + 5;
            return boosted;
        } else {
            int trimmed = val - rem;
            return trimmed;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter start num: ");
        int start = sc.nextInt();
        System.out.println();
        System.out.print("Enter tag char: ");
        char tag = sc.next().charAt(0);
        System.out.println();
        int[] outNums = new int[5];
        char[] outTags = new char[5];
        int count = 0;
        for (int i = 0; i < 5; i++) {
            if (i == 1) {
                continue;
            }
            if (i == 4) {
                break;
            }
            int cur = start + i;
            int res = stepScore(cur, 3);
            outNums[count] = res;
            outTags[count] = tag;
            count = count + 1;
        }
        int idx = 0;
        while (idx < count) {
            int numVal = outNums[idx];
            char tagVal = outTags[idx];
            System.out.print(numVal);
            System.out.print(':');
            System.out.println(tagVal);
            idx = idx + 1;
        }
        int half = start / 2;
        int dbl = half * 2;
        System.out.print("Evened: ");
        System.out.println(dbl);
    }
}