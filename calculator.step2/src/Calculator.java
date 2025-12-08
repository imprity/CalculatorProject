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

    public ArrayList<CalculationResult> savedResults = new ArrayList<>();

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
            case '+':
                try {
                    result.result = Math.addExact(a, b);
                } catch (ArithmeticException e) {
                    result.errorType = ErrorType.OVERFLOW;
                    result.errorMsg = String.format("덧셈중 오버플로우 발생, 오버플로우 값: %d.", a + b);
                }
                break;
            case '-':
                try {
                    result.result = Math.subtractExact(a, b);
                } catch (ArithmeticException e) {
                    result.errorType = ErrorType.OVERFLOW;
                    result.errorMsg = String.format("뺄셈중 오버플로우 발생, 오버플로우 값: %d.", a - b);
                }
                break;
            case '*':
                try {
                    result.result = Math.multiplyExact(a, b);
                } catch (ArithmeticException e) {
                    result.errorType = ErrorType.OVERFLOW;
                    result.errorMsg = String.format("곱셈중 오버플로우 발생, 오버플로우 값: %d.", a * b);
                }
                break;
            case '/':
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
