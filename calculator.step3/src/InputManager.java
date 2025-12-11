import java.util.ArrayList;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.math.MathContext;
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
    final private Scanner scanner = new Scanner(System.in);

    public String getLineFromUser(String question, boolean triggerCommand) {
        System.out.print(question);

        String line;

        while (true) {
            line = scanner.findWithinHorizon(SCANNER_PATTERN, 0);

            if (line == null) {
                scanner.close();
                System.exit(0); // 유저가 인풋을 누르는 것을 종료하였습니다.
            }

            line = line.trim();

            if (!triggerCommand) {
                return line;
            }

            boolean foundCommand = false;

            for (final CommandCallback cb : callbacks) {
                if (cb.getName().equals(line)) {
                    cb.onTrigger();
                    foundCommand = true;
                    break;
                }
            }

            if (!foundCommand) {
                break;
            } else {
                System.out.print(question);
            }
        }

        return line;
    }

    public void close() {
        scanner.close();
    }

    public static class ValidationResult<T> {
        public final T value;
        public final boolean isValid;
        public final String rejectionReason;

        ValidationResult(T value, boolean isValid, String rejectionReason) {
            this.value = value;
            this.isValid = isValid;
            this.rejectionReason = rejectionReason;
        }
    }

    public static ValidationResult<Long> validateLong(
        String input,
        boolean acceptOnlyPositive
    ) {
        long result;

        if (input.isEmpty()) {
            return new ValidationResult<>(
                0L, false, "아무 입력도 하지 않으셨습니다"
            );
        }

        // BigInteger객체 생성을 시도함으로써 user가 정수를 입력했는지 확인
        //
        // TODO: BigInteger지원
        try {
            new BigInteger(input);
        } catch (NumberFormatException e) {
            return new ValidationResult<>(
                0L, false, String.format("%s는 숫자가 아닙니다", input)
            );
        }

        // Long은
        // -9,223,372,036,854,775,808 부터
        // 9,223,372,036,854,775,807 까지 밖에 저장을 못함으로 체크
        try {
            result = Long.parseLong(input);
        } catch (NumberFormatException e) {
            return new ValidationResult<>(
                0L, false, String.format("%s는 너무 큰 숫자 입니다", input)
            );
        }

        // 양의 정수인지 확인
        if (acceptOnlyPositive && result < 0) {
            return new ValidationResult<>(
                0L, false, String.format("%s는 음수 입니다", input)
            );
        }

        return new ValidationResult<>(
            result, true, ""
        );
    }

    public static ValidationResult<BigDecimal> validateBigDecimal(
        String input
    ) {
        BigDecimal result;

        if (input.isEmpty()) {
            return new ValidationResult<>(
                BigDecimal.ZERO, false, "아무 입력도 하지 않으셨습니다"
            );
        }

        try {
            result = new BigDecimal(input, MathContext.DECIMAL128);
        } catch (NumberFormatException e) {
            return new ValidationResult<>(
                BigDecimal.ZERO, false, String.format("%s는 숫자가 아닙니다", input)
            );
        }

        return new ValidationResult<>(
            result, true, ""
        );
    }

    public static ValidationResult<Calculator.OpCode> validateOp(
        String input
    ) {

        if (input.isEmpty()) {
            return new ValidationResult<>(
                Calculator.OpCode.NONE, false, "기호 를 입력 안하셨습니다"
            );
        }

        char c = input.charAt(0);

        Calculator.OpCode op = Calculator.charToOpCode(c);

        if (!Calculator.isOpSupported(op)) {
            return new ValidationResult<>(
                Calculator.OpCode.NONE, false, String.format("알수 없는 사칙연산 기호 \"%c\"", c)
            );
        }

        return new ValidationResult<>(
            op, true, ""
        );
    }
}
