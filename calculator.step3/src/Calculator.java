import java.util.ArrayList;

public class Calculator {
    public enum OpCode {
        NONE('\0'),
        PLUS('+'),
        MINUS('-'),
        DIVIDE('/'),
        MULTIPLY('*');

        final public char opChar;

        OpCode(char opChar) {
            this.opChar = opChar;
        }

        @Override
        public String toString() {
            // TODO : \0같은 캐릭터는 escape된 형태로 보여주기
            return "" + this.opChar;
        }
    }

    public static OpCode charToOpCode(char opChar) {
        for (OpCode op : OpCode.class.getEnumConstants()) {
            if (op.opChar == opChar) {
                return op;
            }
        }
        
        return OpCode.NONE;
    }

    public static boolean isOpSupported(OpCode opCode) {
        return opCode != OpCode.NONE;
    }

    public enum ErrorType {
        NONE(),
        OVERFLOW(),
        UNSUPPORTED_OPCODE(),
        DIVIDE_BY_ZERO()
    }

    public static class CalculationResult {
        private long a;
        private long b;

        private OpCode opCode;

        private long result;

        private ErrorType errorType;

        private String errorMsg;

        public long getA() {
            return a;
        }

        public long getB() {
            return b;
        }

        public OpCode getOpCode() {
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
                "%d %s %d = %d%s",
                a, opCode, b, result, errorName
            );
        }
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
        OpCode opCode
    ) {
        CalculationResult result = new CalculationResult();

        result.errorType = ErrorType.NONE;

        result.a = a;
        result.b = b;

        result.opCode = opCode;

        switch (opCode) {
            case PLUS:
                try {
                    result.result = Math.addExact(a, b);
                } catch (ArithmeticException e) {
                    result.errorType = ErrorType.OVERFLOW;
                    result.errorMsg = String.format("덧셈중 오버플로우 발생, 오버플로우 값: %d.", a + b);
                }
                break;
            case MINUS:
                try {
                    result.result = Math.subtractExact(a, b);
                } catch (ArithmeticException e) {
                    result.errorType = ErrorType.OVERFLOW;
                    result.errorMsg = String.format("뺄셈중 오버플로우 발생, 오버플로우 값: %d.", a - b);
                }
                break;
            case MULTIPLY:
                try {
                    result.result = Math.multiplyExact(a, b);
                } catch (ArithmeticException e) {
                    result.errorType = ErrorType.OVERFLOW;
                    result.errorMsg = String.format("곱셈중 오버플로우 발생, 오버플로우 값: %d.", a * b);
                }
                break;
            case DIVIDE:
                if (b == 0) {
                    result.errorType = ErrorType.DIVIDE_BY_ZERO;
                    result.errorMsg = "나눗셈 연산에서 분모(두번째 정수)에 0이 입력될 수 없습니다.";
                } else {
                    result.result = a / b;
                }
                break;
            default:
                result.errorType = ErrorType.UNSUPPORTED_OPCODE;
                result.errorMsg = String.format("알수 없는 사칙연산 기호 \"%s\".", opCode);
                break;
        }

        return result;
    }
}
