import java.util.Scanner;

public class program {

    public static void takecharinputandoutput() {
        Scanner sc = new Scanner(System.in);
        char[] chars = new char[5];
        for (int j = 0; j < 5; j++) {
            char ch = sc.next().charAt(0);
            chars[j] = ch;
        }
        for (int j = 0; j < 5; j++) {
            System.out.print(chars[j]);
        }
        System.out.println();
        sc.close();
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter a number N");
        int N = sc.nextInt();
        if (N < 10) {
            System.out.println("Number is less than 10");
        } else {
            System.out.println("Number is more or equal to 10");
        }

        int[] arr = new int[N];

        for (int i = 0; i < 5; i++) {
            arr[i] = i;
        }

        for (int i = 0; i < 5; i++) {
            System.out.println(arr[i]);
        }

        int i = 0;

        while (true) {
            if (i > 3) {
                break;
            } else if (i == 1) {
                i++;
                continue;
            }
            System.out.println(i);
            i++;
        }

        takecharinputandoutput();
        sc.close();
    }
}