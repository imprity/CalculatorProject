import java.util.ArrayList;

public class Calculator {
    public enum ErrorType {
        NONE(),
        OVERFLOW(),
        UNSUPPORTED_OPCODE(),
        DIVIDE_BY_ZERO()
    }

    public static class CalculationResult {
        private long a;
        private long b;

        private char opCode;

        private long result;

        private ErrorType errorType;

        private String errorMsg;

        public long getA() {
            return a;
        }

        public long getB() {
            return b;
        }

        public char getOpCode() {
            return opCode;
        }

        public long getResult() {
            return result;
        }

        public ErrorType getErrorType() {
            return errorType;
        }

        public String getErrorMsg() {
            return errorMsg;
        }

        @Override
        public String toString() {
            String errorName = "";

            if (errorType != ErrorType.NONE) {
                errorName = " " + errorType.name();
            }

            return String.format(
                "%d %c %d = %d%s",
                a, opCode, b, result, errorName
            );
        }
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

    private final ArrayList<CalculationResult> savedResults = new ArrayList<>();

    public int getResultCount() {
        return savedResults.size();
    }

    public void pushResult(CalculationResult result) {
        savedResults.add(result);
    }

    public CalculationResult getMostRecentResult() {
        return savedResults.get(savedResults.size() - 1);
    }

    public CalculationResult getResultAt(int index) {
        return savedResults.get(index);
    }

    public CalculationResult deleteOldestResult() {
        return savedResults.remove(0);
    }

    public CalculationResult calculate(
        long a, long b,
        char opCode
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

        return result;
    }
}
