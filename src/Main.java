import java.util.Random;
import java.util.Scanner;

class NotEnoughMoneyException extends Exception {
    public NotEnoughMoneyException(String message) {
        super(message);
    }
}

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static Random random = new Random();

    public static void main(String[] args) {
        Debugger.reset();
        Debugger.enter("main", (Object[]) args);

        System.out.println("=== БАНКОВСКОЕ ПРИЛОЖЕНИЕ ===");
        System.out.println("Включить режим отладки? (да/нет):");
        String debugChoice = scanner.nextLine();
        Debugger.setEnabled(debugChoice.equalsIgnoreCase("да"));

        Debugger.breakpoint("Старт банковской операции");

        try {
            Debugger.enter("генерация баланса");
            int balance = random.nextInt(10001);
            Debugger.watch("начальный баланс", balance + " руб.");
            Debugger.exit("генерация баланса", balance);

            System.out.println("Ваш текущий баланс: " + balance + " руб.");

            int amount = getWithdrawalAmount();
            Debugger.watch("запрошенная сумма", amount + " руб.");

            processWithdrawal(balance, amount);

        } catch (Exception e) {
            System.out.println("Непредвиденная ошибка: " + e.getMessage());
            Debugger.watch("непредвиденное исключение", e);
        }

        Debugger.breakpoint("Конец банковской операции");
        Debugger.exit("main", "завершено");
        scanner.close();
    }

    private static int getWithdrawalAmount() {
        Debugger.enter("getWithdrawalAmount");

        int amount = 0;
        boolean validInput = false;

        while (!validInput) {
            try {
                System.out.print("Сколько денег вы хотите снять? ");
                String input = scanner.nextLine();
                Debugger.watch("ввод пользователя", input);

                amount = Integer.parseInt(input);
                Debugger.watch("сумма (число)", amount + " руб.");

                if (amount > 0) {
                    validInput = true;
                    Debugger.watch("проверка", "сумма положительная");
                } else {
                    System.out.println("Сумма должна быть больше 0!");
                    Debugger.watch("проверка", "сумма <= 0");
                }

            } catch (NumberFormatException e) {
                System.out.println("Ошибка! Введите целое число.");
                Debugger.watch("проверка", "не число");
            }
        }

        Debugger.exit("getWithdrawalAmount", amount);
        return amount;
    }

    private static void processWithdrawal(int balance, int amount) {
        Debugger.enter("processWithdrawal", "баланс=" + balance + ", запрос=" + amount);

        Debugger.watch("сравнение", amount + " > " + balance + "?");

        try {
            if (amount > balance) {
                Debugger.watch("результат", "недостаточно средств");
                throw new NotEnoughMoneyException("Сорян, ты нищий, берем кредит и списываем все твое имущество лол. Вы забанены в банке на 100 лет.");
            } else {
                Debugger.watch("результат", "достаточно средств");
                int newBalance = balance - amount;
                Debugger.watch("новый баланс", newBalance + " руб.");

                System.out.println("Успешно выведено " + amount + " руб.");
                System.out.println("Остаток на балансе: " + newBalance + " руб.");

                Debugger.check(newBalance == balance - amount,
                        "Новый баланс должен быть " + (balance - amount));
            }
        } catch (NotEnoughMoneyException e) {
            Debugger.watch("исключение", e.getMessage());
            Debugger.breakpoint("Перехвачено исключение NotEnoughMoneyException");

            System.out.println(e.getMessage());
            int newBalance = 0;
            Debugger.watch("баланс обнулён", newBalance);
            System.out.println("Теперь у тебя навсегда " + newBalance + " руб.");

            Debugger.check(newBalance == 0, "Баланс должен быть 0");
        } finally {
            Debugger.watch("блок finally", "выполняется закрытие ресурсов");
            Debugger.exit("processWithdrawal", "обработано");
        }
    }
}