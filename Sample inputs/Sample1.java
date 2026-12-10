import java.util.Scanner;

public class Sample1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter n: ");
        int n = sc.nextInt();

        int sum = 0;

        for (int i = 1; i <= n; i++) {
            sum = sum + i;
        }

        System.out.println();
        System.out.print("Sum: ");
        System.out.print(sum);

        System.out.println();
        int half = sum / 2;
        int twiceHalf = half * 2;

        if (twiceHalf == sum) {
            System.out.print("Even sum");
        } else {
            System.out.print("Odd sum");
        }
    }
}