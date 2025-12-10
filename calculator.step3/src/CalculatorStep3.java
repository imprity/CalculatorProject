import java.util.function.Predicate;
import java.util.List;
import java.math.BigDecimal;

public class CalculatorStep3 {
    private static final Calculator calculator = new Calculator();
    private static final InputManager inputManager = new InputManager();

    public static void main(String[] args) {
        addCommands();

        calculationLoop();
    }

    // 계산중 할 수 있는 코맨드를 추가합니다.
    private static void addCommands() {
        inputManager.addCommand(new InputManager.CommandCallback() {
            public String getName() {
                return "exit";
            }

            public void onTrigger() {
                inputManager.close();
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

        // =======================
        // filter 코맨드 추가
        // =======================
        FilterCommand listBigger = new FilterCommand(
            "list-bigger",
            "list-bigger : 계산 기록중 입력 숫자 보다 결과가 큰 계산 출력"
        ) {
            @Override
            public Predicate<Calculator.CalculationResult<?, ?>> getFilter() {
                return ((r) -> r.getResult().compareTo(getValue()) > 0);
            }
        };
        listBigger.addCommand();

        FilterCommand listSmaller = new FilterCommand(
            "list-smaller",
            "list-smaller : 계산 기록중 입력 숫자 보다 결과가 작은 계산 출력"
        ) {
            @Override
            public Predicate<Calculator.CalculationResult<?, ?>> getFilter() {
                return ((r) -> r.getResult().compareTo(getValue()) < 0);
            }
        };
        listSmaller.addCommand();

        FilterCommand listSame = new FilterCommand(
            "list-same",
            "list-same : 계산 기록중 입력 숫자와 결과가 같은 계산 출력"
        ) {
            @Override
            public Predicate<Calculator.CalculationResult<?, ?>> getFilter() {
                return ((r) -> r.getResult().compareTo(getValue()) == 0);
            }
        };
        listSame.addCommand();

        FilterCommand[] filterCommands = new FilterCommand[]{
            listBigger,
            listSmaller,
            listSame,
        };

        inputManager.addCommand(new InputManager.CommandCallback() {
            public String getName() {
                return "help";
            }

            public void onTrigger() {
                System.out.println("");
                System.out.println("help : 도움말 출력");
                System.out.println("");
                System.out.println("list : 계산 기록 출력");
                System.out.println("");
                for (FilterCommand fc : filterCommands) {
                    System.out.println(fc.helpMsg);
                }
                System.out.println("");
                System.out.println("del-list : 계산 기록 삭제");
                System.out.println("");
                System.out.println("exit : 프로그램 종료");
                System.out.println("");
            }
        });
    }

    // 이벤트 루프
    private static void calculationLoop() {
        //noinspection InfiniteLoopStatement
        while (true) {
            // ==============================
            // 숫자 입력 받기
            // ==============================
            BigDecimal a;
            BigDecimal b;

            while (true) {
                String input = inputManager.getLineFromUser("첫번째 숫자를 입력하세요: ", true);
                InputManager.ValidationResult<BigDecimal> val = InputManager.validateBigDecimal(input);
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
                InputManager.ValidationResult<BigDecimal> val = InputManager.validateBigDecimal(input);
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

    private static abstract class FilterCommand {
        private BigDecimal value;

        final public String name;
        final public String helpMsg;

        public BigDecimal getValue() {
            return this.value;
        }

        public FilterCommand(String name, String helpMsg) {
            this.name = name;
            this.helpMsg = helpMsg;
        }

        abstract public Predicate<Calculator.CalculationResult<?, ?>> getFilter();

        public void addCommand() {
            inputManager.addCommand(new InputManager.CommandCallback() {
                public String getName() {
                    return name;
                }

                public void onTrigger() {
                    if (calculator.getResultCount() <= 0) {
                        System.out.println("계산한 기록이 없습니다");
                        return;
                    }

                    String input = inputManager.getLineFromUser("필터 숫자를 입력하세요: ", false);
                    InputManager.ValidationResult<BigDecimal> val = InputManager.validateBigDecimal(input);
                    if (!val.isValid) {
                        System.out.printf("%s.\n", val.rejectionReason);
                        return;
                    }

                    value = val.value;
                    List<Calculator.CalculationResult<?, ?>> filtered = calculator
                        .filter(getFilter());

                    if (!filtered.isEmpty()) {
                        for (int i = 0; i < filtered.size(); i++) {
                            System.out.printf("(%d) %s\n", i, filtered.get(i));
                        }
                    } else {
                        System.out.println("조건에 맞는 계산이 없습니다.");
                    }
                }
            });
        }
    }

}
