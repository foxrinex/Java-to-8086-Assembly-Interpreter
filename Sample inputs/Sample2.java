import java.util.Scanner;

public class Sample2 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter lowercase letter: ");
        char ch = sc.next().charAt(0);

        System.out.println();
        int upper = ch - 32;

        System.out.print("Uppercase: ");
        System.out.print((char) upper);

        System.out.println();
        System.out.print("Enter count: ");
        int count = sc.nextInt();

        System.out.println();
        while (count > 0) {
            System.out.print(count);
            System.out.print(' ');
            count = count - 1;
        }
    }
}
