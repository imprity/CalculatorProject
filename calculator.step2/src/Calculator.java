import java.util.ArrayList;

public class Calculator {
    public enum ErrorType {
        NONE(),
        OVERFLOW(),
        UNSUPPORTED_OPCODE(),
        DIVIDE_BY_ZERO()
    }

    public static class CalculationResult {
        public long a;
        public long b;

        public char opCode;

        public long result;

        public ErrorType errorType;

        public String errorMsg;
    }

    public static final char OP_NONE = '\0';
    public static final char OP_PLUS = '+';
    public static final char OP_MINUS = '-';
    public static final char OP_DIVIDE = '/';
    public static final char OP_MULTIPLY = '*';

    // 물론 final이 큰 의미는 없습니다.
    // 하지만 있으면 다른 사람들이 덜 건들지 않을까요? :)
    @SuppressWarnings("unused")
    public static final char[] ALL_OPS = {
        OP_NONE,
        OP_PLUS,
        OP_MINUS,
        OP_DIVIDE,
        OP_MULTIPLY
    };

    public static final char[] SUPPORTED_OPS = {
        OP_PLUS,
        OP_MINUS,
        OP_DIVIDE,
        OP_MULTIPLY
    };

    public static boolean isOpSupported(char opChar) {
        for (final char c : SUPPORTED_OPS) {
            if (c == opChar) {
                return true;
            }
        }
        return false;
    }

    public final ArrayList<CalculationResult> savedResults = new ArrayList<>();

    public CalculationResult calculate(
        long a, long b,
        char opCode,
        boolean saveResult
    ) {
        CalculationResult result = new CalculationResult();

        result.errorType = ErrorType.NONE;

        result.a = a;
        result.b = b;

        result.opCode = opCode;

        switch (opCode) {
            case OP_PLUS:
                try {
                    result.result = Math.addExact(a, b);
                } catch (ArithmeticException e) {
                    result.errorType = ErrorType.OVERFLOW;
                    result.errorMsg = String.format("덧셈중 오버플로우 발생, 오버플로우 값: %d.", a + b);
                }
                break;
            case OP_MINUS:
                try {
                    result.result = Math.subtractExact(a, b);
                } catch (ArithmeticException e) {
                    result.errorType = ErrorType.OVERFLOW;
                    result.errorMsg = String.format("뺄셈중 오버플로우 발생, 오버플로우 값: %d.", a - b);
                }
                break;
            case OP_MULTIPLY:
                try {
                    result.result = Math.multiplyExact(a, b);
                } catch (ArithmeticException e) {
                    result.errorType = ErrorType.OVERFLOW;
                    result.errorMsg = String.format("곱셈중 오버플로우 발생, 오버플로우 값: %d.", a * b);
                }
                break;
            case OP_DIVIDE:
                if (b == 0) {
                    result.errorType = ErrorType.DIVIDE_BY_ZERO;
                    result.errorMsg = "나눗셈 연산에서 분모(두번째 정수)에 0이 입력될 수 없습니다.";
                } else {
                    result.result = a / b;
                }
                break;
            default:
                result.errorType = ErrorType.UNSUPPORTED_OPCODE;
                result.errorMsg = String.format("알수 없는 사칙연산 기호 \"%c\".", opCode);
                break;
        }

        if (saveResult) {
            savedResults.add(result);
        }

        return result;
    }
}
