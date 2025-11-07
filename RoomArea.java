import java.util.Scanner;

public class RoomArea {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("部屋の間口（m）：");
        double width = sc.nextDouble();

        System.out.print("部屋の奥行（m）：");
        double length = sc.nextDouble();

        double area = width * length;

        System.out.printf("部屋の面積は %.2f 平方メートルです。%n", area);
    }
}

