import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.function.Predicate;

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
        FAILED_TO_PARSE_NUMBER(),
        OVERFLOW(),
        UNSUPPORTED_OPCODE(),
        DIVIDE_BY_ZERO()
    }

    public static class CalculationResult<NA extends Number, NB extends Number> {
        private NA a;
        private NB b;

        private OpCode opCode;

        private BigDecimal result = BigDecimal.ZERO;

        private ErrorType errorType;

        private String errorMsg;

        public NA getA() {
            return a;
        }

        public NB getB() {
            return b;
        }

        public OpCode getOpCode() {
            return opCode;
        }

        public BigDecimal getResult() {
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

            String aStr;
            String bStr;

            if (a instanceof BigDecimal) {
                aStr = Util.formatBigDecimal((BigDecimal) a);
            } else {
                aStr = a.toString();
            }

            if (b instanceof BigDecimal) {
                bStr = Util.formatBigDecimal((BigDecimal) b);
            } else {
                bStr = b.toString();
            }

            return String.format(
                "%s %s %s = %s%s",
                aStr, opCode, bStr, Util.formatBigDecimal(result), errorName
            );
        }
    }

    private final ArrayList<CalculationResult<?, ?>> savedResults = new ArrayList<>();

    public int getResultCount() {
        return savedResults.size();
    }

    public void pushResult(CalculationResult<?, ?> result) {
        savedResults.add(result);
    }

    public CalculationResult<?, ?> getMostRecentResult() {
        return savedResults.get(savedResults.size() - 1);
    }

    public CalculationResult<?, ?> getResultAt(int index) {
        return savedResults.get(index);
    }

    @SuppressWarnings("UnusedReturnValue")
    public CalculationResult<?, ?> deleteOldestResult() {
        return savedResults.remove(0);
    }

    public List<CalculationResult<?, ?>> filter(Predicate<CalculationResult<?, ?>> p) {
        return savedResults.stream().filter(p).collect(Collectors.toList());
    }

    public <NA extends Number, NB extends Number> CalculationResult<NA, NB> calculate(
        NA a, NB b,
        OpCode opCode
    ) {
        CalculationResult<NA, NB> result = new CalculationResult<>();

        result.errorType = ErrorType.NONE;

        result.a = a;
        result.b = b;

        result.opCode = opCode;

        BigDecimal aBD;
        BigDecimal bBD;

        if (a instanceof BigDecimal) {
            aBD = (BigDecimal) a;
        } else {
            try {
                aBD = new BigDecimal(a.toString(), MathContext.DECIMAL128);
            } catch (NumberFormatException | ArithmeticException e) {
                result.errorType = ErrorType.FAILED_TO_PARSE_NUMBER;
                result.errorMsg = String.format("a %s를 숫자로 읽는데 실패 했습니다.", a);
                return result;
            }
        }

        if (b instanceof BigDecimal) {
            bBD = (BigDecimal) b;
        } else {
            try {
                bBD = new BigDecimal(b.toString(), MathContext.DECIMAL128);
            } catch (NumberFormatException | ArithmeticException e) {
                result.errorType = ErrorType.FAILED_TO_PARSE_NUMBER;
                result.errorMsg = String.format("b %s를 숫자로 읽는데 실패 했습니다.", b);
                return result;
            }
        }

        switch (opCode) {
            case PLUS:
                result.result = aBD.add(bBD, MathContext.DECIMAL128);
                break;
            case MINUS:
                result.result = aBD.subtract(bBD, MathContext.DECIMAL128);
                break;
            case MULTIPLY:
                result.result = aBD.multiply(bBD, MathContext.DECIMAL128);
                break;
            case DIVIDE:
                try {
                    result.result = aBD.divide(bBD, MathContext.DECIMAL128);
                } catch (ArithmeticException e) {
                    result.errorType = ErrorType.DIVIDE_BY_ZERO;
                    result.errorMsg = "나눗셈 연산에서 분모(두번째 정수)에 0이 입력될 수 없습니다.";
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
