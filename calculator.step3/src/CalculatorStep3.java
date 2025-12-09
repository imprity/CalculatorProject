import java.math.BigDecimal;

public class CalculatorStep3 {
    private static final Calculator calculator = new Calculator();
    private static final InputManager inputManager = new InputManager();

    public static void main(String[] args) {
        inputManager.addCommand(new InputManager.CommandCallback() {
            public String getName() {
                return "exit";
            }

            public void onTrigger() {
                System.exit(0);
            }
        });

        inputManager.addCommand(new InputManager.CommandCallback() {
            public String getName() {
                return "list";
            }

            public void onTrigger() {
                if (calculator.getResultCount() <= 0) {
                    System.out.println("계산한 기록이 없습니다");
                } else {
                    for (int i = 0; i < calculator.getResultCount(); i++) {
                        System.out.printf("(%d) %s\n", i, calculator.getResultAt(i));
                    }
                }
            }
        });

        inputManager.addCommand(new InputManager.CommandCallback() {
            public String getName() {
                return "del-list";
            }

            public void onTrigger() {
                if (calculator.getResultCount() <= 0) {
                    System.out.println("삭제할 기록이 없습니다.");
                    return;
                }

                String input = inputManager.getLineFromUser("삭제할 기록 수를 입력하세요: ", false);
                InputManager.ValidationResult<Long> val = InputManager.validateLong(input, true);
                if (!val.isValid) {
                    System.out.printf("%s.\n", val.rejectionReason);
                    return;
                }

                long delCount = Math.min(val.value, calculator.getResultCount());
                for (int i = 0; i < delCount; i++) {
                    calculator.deleteOldestResult();
                }

                System.out.printf("기록 %d건을 삭제했습니다.\n", delCount);
            }
        });

        inputManager.addCommand(new InputManager.CommandCallback() {
            public String getName() {
                return "help";
            }

            public void onTrigger() {
                System.out.println("help : 도움말 출력");
                System.out.println("list : 계산 기록 출력");
                System.out.println("del-list : 계산 기록 삭제");
                System.out.println("exit : 프로그램 종료");
            }
        });

        //noinspection InfiniteLoopStatement
        while (true) {
            // ==============================
            // 숫자 입력 받기
            // ==============================
            BigDecimal a;
            BigDecimal b;

            while (true) {
                String input = inputManager.getLineFromUser("첫번째 숫자를 입력하세요: ", true);
                InputManager.ValidationResult<BigDecimal> val = InputManager.validateBigDecimal(input, true);
                if (val.isValid) {
                    a = val.value;
                    break;
                } else {
                    System.out.printf("%s. 다시 입력해주세요.\n", val.rejectionReason);
                }
            }
            System.out.printf("첫번째 숫자는 %s입니다.\n", Util.formatBigDecimal(a));

            while (true) {
                String input = inputManager.getLineFromUser("두번째 숫자를 입력하세요: ", true);
                InputManager.ValidationResult<BigDecimal> val = InputManager.validateBigDecimal(input, true);
                if (val.isValid) {
                    b = val.value;
                    break;
                } else {
                    System.out.printf("%s. 다시 입력해주세요.\n", val.rejectionReason);
                }
            }
            System.out.printf("두번째 숫자는 %s입니다.\n", Util.formatBigDecimal(b));

            // ==============================
            // 사칙연산 기호 입력 받기
            // ==============================
            Calculator.OpCode opCode;

            while (true) {
                String input = inputManager.getLineFromUser("사칙 연산 기호를 입력해세요: ", true);
                InputManager.ValidationResult<Calculator.OpCode> val = InputManager.validateOp(input);
                if (val.isValid) {
                    opCode = val.value;
                    break;
                } else {
                    System.out.printf("%s. 다시 입력해주세요.\n", val.rejectionReason);
                }
            }

            // ==============================
            // 계산 수행
            // ==============================
            Calculator.CalculationResult<?, ?> result = calculator.calculate(a, b, opCode);

            calculator.pushResult(result);

            if (result.getErrorType() == Calculator.ErrorType.NONE) {
                System.out.println("결과: " + Util.formatBigDecimal(result.getResult()));
            } else {
                System.out.println(result.getErrorMsg());
            }
            System.out.println("더 계산하시겠습니까? (exit 종료) (help 도움말)");
        }
    }
}
