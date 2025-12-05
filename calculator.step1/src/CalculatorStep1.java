import java.util.Scanner;

public class CalculatorStep1 {
    public static void main(String[] args) {
        long a = 0;
        long b = 0;

        a = getLongFromUser("첫 번째 양의 정수를 입력하세요: ");
        System.out.printf("첫번째 양의 정수는 %d입니다.\n", a);

        b = getLongFromUser("두 번째 양의 정수를 입력하세요: ");
        System.out.printf("두번째 양의 정수는 %d입니다.\n", b);
    }

    public static long getLongFromUser(
        String question
    ) {
        System.out.print(question);

        Scanner scanner = new Scanner(System.in);

        long input = 0;

        while (true) {
            String line = "";

            // 아래 try catch는 ctr-c를 눌러 SIGINT를 보냈을 경우를
            // 처리하기 위해 있습니다.
            // 
            // 많이 더러워보이긴 하지만 딴 방법이 생각이 안나네요.
            try {
                line = scanner.nextLine();
            } catch (Exception e) {
                // 딱히 핸들링 할 방법이 없음으로 걍 종료
                System.exit(0);
            }

            line = line.trim();

            boolean didParse = true;

            try {
                input = Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.printf("%s는 숫자가 아닙니다. 다시 입력해주세요.\n", line);
                didParse = false;
            }

            // 양의 정수인지 확인
            if (input < 0) {
                System.out.printf("%s는 음수 입니다. 다시 입력해주세요.\n", line);
                didParse = false;
            }

            if (didParse) {
                break;
            }
        }

        return input;
    }
}
