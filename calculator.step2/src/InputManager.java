import java.util.ArrayList;
import java.math.BigInteger;
import java.util.Scanner;

class InputManager {
    public interface CommandCallback {
        String getName();

        void onTrigger();
    }

    private final ArrayList<CommandCallback> callbacks = new ArrayList<>();

    public void addCommand(CommandCallback command) {
        callbacks.add(command);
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
    final Scanner scanner = new Scanner(System.in);

    public String getLineFromUser(String question) {
        System.out.print(question);

        String line;

        while (true) {
            line = scanner.findWithinHorizon(SCANNER_PATTERN, 0);

            if (line == null) {
                System.exit(0); // 유저가 인풋을 누르는 것을 종료하였습니다.
            }

            line = line.trim();

            boolean triggeredCommand = false;

            for (final CommandCallback cb : callbacks) {
                if (cb.getName().equals(line)) {
                    cb.onTrigger();
                    triggeredCommand = true;
                    break;
                }
            }

            if (!triggeredCommand) {
                break;
            } else {
                System.out.print(question);
            }
        }

        return line;
    }

    public long getLongFromUser(
        String question,
        boolean acceptOnlyPositive
    ) {
        long input;

        while (true) {
            String line;

            line = getLineFromUser(question);

            line = line.trim();

            if (line.isEmpty()) {
                System.out.print("아무 입력도 하지 않으셨습니다. 다시 입력해주세요.\n");
                continue;
            }

            // BigInteger객체 생성을 시도함으로써 user가 정수를 입력했는지 확인
            //
            // TODO: BigInteger지원
            try {
                new BigInteger(line);
            } catch (NumberFormatException e) {
                System.out.printf("%s는 숫자가 아닙니다. 다시 입력해주세요.\n", line);
                continue;
            }

            // Long은
            // -9,223,372,036,854,775,808 부터
            // 9,223,372,036,854,775,807 까지 밖에 저장을 못함으로 체크
            try {
                input = Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.printf("%s는 너무 큰 숫자 입니다. 다시 입력해주세요.\n", line);
                continue;
            }

            // 양의 정수인지 확인
            if (acceptOnlyPositive && input < 0) {
                System.out.printf("%s는 음수 입니다. 다시 입력해주세요.\n", line);
                continue;
            }

            break;
        }

        return input;
    }

    public char getOpCodeFromUser(
        String question
    ) {
        //noinspection UnusedAssignment
        char opCode = 0;

        while (true) {
            String line = getLineFromUser(question);

            if (line.isEmpty()) {
                System.out.print("기호 를 입력 안하셨습니다. 다시 입력해주세요\n");
                continue;
            }

            opCode = line.charAt(0);

            if (!Calculator.isOpSupported(opCode)) {
                System.out.printf("알수 없는 사칙연산 기호 \"%c\". 다시 입력해주세요.\n", opCode);
                continue;
            }

            break;
        }

        return opCode;
    }
}
