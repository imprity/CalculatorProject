import java.util.Scanner;
import java.math.BigInteger;

public class CalculatorStep1 {
    public static void main(String[] args) {
        // ======================
        // 숫자 2개 입력 받기
        // ======================
        long a = 0;
        long b = 0;

        a = getLongFromUser("첫 번째 양의 정수를 입력하세요: ", true);
        System.out.printf("첫번째 양의 정수는 %d입니다.\n", a);

        b = getLongFromUser("두 번째 양의 정수를 입력하세요: ", true);
        System.out.printf("두번째 양의 정수는 %d입니다.\n", b);

        // ==============================
        // 사칙연산 기호 입력 받기
        // ==============================
        System.out.print("사칙연산 기호를 입력하세요: ");
        char opCode = 0;

        Scanner scanner = new Scanner(System.in);

        // 아래 try catch는 ctr-c를 눌러 SIGINT를 보냈을 경우를
        // 처리하기 위해 있습니다.
        // 
        // 많이 더러워보이긴 하지만 딴 방법이 생각이 안나네요.
        try {
            opCode = scanner.nextLine().charAt(0);
        } catch (Exception e) {
            // 딱히 핸들링 할 방법이 없음으로 걍 종료
            System.exit(0);
        }
        System.out.printf("기호 %s를 입력하셨습니다.\n", opCode);

        // ==============================
        // 실제 계산 수행
        // ==============================
        long result = 0;

        // TODO: 오버플로우도 해결해야 하나?

        switch (opCode) {
            case '+':
                result = a + b;
                break;
            case '-':
                result = a - b;
                break;
            case '*':
                result = a * b;
                break;
            case '/':
                if (b == 0) {
                    System.out.println("나눗셈 연산에서 분모(두번째 정수)에 0이 입력될 수 없습니다.");
                    return;
                }

                result = a / b;
                break;
            default:
                System.out.printf("알수 없는 사칙 연산 문 %c\n", opCode);
                return;
        }

        System.out.println("결과: " + result);
    }

    public static long getLongFromUser(
        String question,
        boolean acceptOnlyPositive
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

            // Long은 
            // -9,223,372,036,854,775,808 부터 
            // 9,223,372,036,854,775,807 까지 밖에 저장을 못함으로
            // BigInteger객체 생성을 시도함으로써 user가 숫자를 입력했는지 확인
            //
            // TODO: BigInteger지원
            try {
                new BigInteger(line);
            } catch (NumberFormatException e) {
                System.out.printf("%s는 숫자가 아닙니다. 다시 입력해주세요.\n", line);
                System.out.print(question);
                continue;
            }

            try {
                input = Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.printf("%s는 너무 큰 숫자 입니다. 다시 입력해주세요.\n", line);
                System.out.print(question);
                continue;
            }

            // 양의 정수인지 확인
            if (acceptOnlyPositive && input < 0) {
                System.out.printf("%s는 음수 입니다. 다시 입력해주세요.\n", line);
                System.out.print(question);
                continue;
            }

            break;
        }

        return input;
    }
}
