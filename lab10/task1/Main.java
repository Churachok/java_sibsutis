package lab10.task1;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("Runnable.run не возвращает результат и не объявляет checked exception. submit(Runnable) возвращает Future со значением null.");
        System.out.println("Callable.call возвращает значение и может объявлять checked exception. Ошибка задачи приходит через ExecutionException.getCause().");
        try {
            new FutureDemo().run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Главный поток прерван, флаг восстановлен.");
        }
        System.out.println("TimeoutException от get означает окончание ожидания. Даже TimeoutException внутри ExecutionException является ошибкой самой задачи.");
        System.out.println("Interrupt — запрос: задача должна проверять флаг или использовать прерываемые операции. Он не убивает поток принудительно.");
    }
}
