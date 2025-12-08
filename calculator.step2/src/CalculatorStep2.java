import java.math.BigInteger;
import java.util.Scanner;

public class CalculatorStep2 {
    public static Calculator calculator = new Calculator();

    public static void main(String[] args) {
        char[] validOpCodes = new char[]{'+', '-', '*', '/'};

        //noinspection InfiniteLoopStatement
        while (true) {
            long a;
            long b;

            a = getLongFromUser("첫 번째 양의 정수를 입력하세요: ", true);
            System.out.printf("첫번째 양의 정수는 %d입니다.\n", a);

            b = getLongFromUser("두 번째 양의 정수를 입력하세요: ", true);
            System.out.printf("두번째 양의 정수는 %d입니다.\n", b);

            // ==============================
            // 사칙연산 기호 입력 받기
            // ==============================
            char opCode;

            opCode = getOpCodeFromUser(
                validOpCodes,
                "사칙 연산 기호를 입력해세요: "
            );

            Calculator.CalculationResult result = calculator.calculate(a, b, opCode, true);

            if (result.errorType == Calculator.ErrorType.NONE) {
                System.out.println("결과: " + result.result);
            } else {
                System.out.println(result.errorMsg);
            }
            System.out.println("더 계산하시겠습니까? (exit 입력 시 종료)");
        }
    }


    // \n\r\u2028\u2029\u0085            - 줄바꿈 문자들 (java.util.Scanner LINE_SEPARATOR_PATTERN 에서 복붙)
    // [^\n\r\u2028\u2029\u0085]*        - 줄바꿈 문자가 아닌 것의 연속
    // (?:\r\n|[\n\r\u2028\u2029\u0085]) - \r\n 이나 혹은 하나의 줄바꿈 문자
    //
    // 마지막이 [\n\r\u2028\u2029\u0085]+ 가 아닌 (?:\r\n|[\n\r\u2028\u2029\u0085])인 이유는
    //
    // 예를 들어 scanner의 버퍼에 '안녕\r'이 들어있을경우 전자의 경우, scanner가 '이정도면 됬지뭐' 하고 일찍 matching을 해버립니다.
    // 하지만 후자의 경우 scanner의 버퍼에 '안녕\r'이 들어있을경우, '잠깐! \n이 추가 되면 matching이 달라질 수도 있어! 입력 더줘!' 하고 잘 기다려 줍니다.
    private static final String SCANNER_PATTERN = "[^\n\r\u2028\u2029\u0085]*(?:\r\n|[\n\r\u2028\u2029\u0085])";
    static final Scanner scanner = new Scanner(System.in);

    public static String getLineFromUser() {
        String line;

        line = scanner.findWithinHorizon(SCANNER_PATTERN, 0);

        if (line == null) {
            System.exit(0); // 유저가 인풋을 누르는 것을 종료하였습니다.
        }

        line = line.trim();

        if (line.equals("exit")) {
            System.exit(0); // 유저가 인풋을 누르는 것을 종료하였습니다.
        }

        return line;
    }

    public static long getLongFromUser(
        String question,
        boolean acceptOnlyPositive
    ) {
        System.out.print(question);

        long input;

        while (true) {
            String line;

            line = getLineFromUser();

            line = line.trim();

            if (line.isEmpty()) {
                System.out.print("아무 입력도 하지 않으셨습니다. 다시 입력해주세요.\n");
                System.out.print(question);
                continue;
            }

            // BigInteger객체 생성을 시도함으로써 user가 정수를 입력했는지 확인
            //
            // TODO: BigInteger지원
            try {
                new BigInteger(line);
            } catch (NumberFormatException e) {
                System.out.printf("%s는 숫자가 아닙니다. 다시 입력해주세요.\n", line);
                System.out.print(question);
                continue;
            }

            // Long은
            // -9,223,372,036,854,775,808 부터
            // 9,223,372,036,854,775,807 까지 밖에 저장을 못함으로 체크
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

    public static char getOpCodeFromUser(
        char[] validOpCodes,
        String question
    ) {
        System.out.print(question);

        //noinspection UnusedAssignment
        char opCode = 0;

        while (true) {
            String line = getLineFromUser();

            if (line.isEmpty()) {
                System.out.print("기호 를 입력 안하셨습니다. 다시 입력해주세요\n");
                System.out.print(question);
                continue;
            }

            opCode = line.charAt(0);

            boolean isValidOpCode = false;

            for (final char c : validOpCodes) {
                if (c == opCode) {
                    isValidOpCode = true;
                    break;
                }
            }

            if (!isValidOpCode) {
                System.out.printf("알수 없는 사칙연산 기호 \"%c\". 다시 입력해주세요.\n", opCode);
                System.out.print(question);
                continue;
            }

            break;
        }

        return opCode;
    }
}
