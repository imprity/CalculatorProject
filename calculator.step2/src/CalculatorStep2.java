public class CalculatorStep2 {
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
                return "help";
            }

            public void onTrigger() {
                System.out.println("help : 도움말 출력");
                System.out.println("list : 계산 기록 출력");
                System.out.println("exit : 프로그램 종료");
            }
        });

        //noinspection InfiniteLoopStatement
        while (true) {
            long a;
            long b;

            a = inputManager.getLongFromUser("첫 번째 양의 정수를 입력하세요: ", true);
            System.out.printf("첫번째 양의 정수는 %d입니다.\n", a);

            b = inputManager.getLongFromUser("두 번째 양의 정수를 입력하세요: ", true);
            System.out.printf("두번째 양의 정수는 %d입니다.\n", b);

            // ==============================
            // 사칙연산 기호 입력 받기
            // ==============================
            char opCode;

            opCode = inputManager.getOpCodeFromUser(
                "사칙 연산 기호를 입력해세요: "
            );

            Calculator.CalculationResult result = calculator.calculate(a, b, opCode);

            calculator.pushResult(result);

            if (result.getErrorType() == Calculator.ErrorType.NONE) {
                System.out.println("결과: " + result.getResult());
            } else {
                System.out.println(result.getErrorMsg());
            }
            System.out.println("더 계산하시겠습니까? (exit 종료) (help 도움말)");
        }
    }
}
