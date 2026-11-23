package lab10.task6;

import java.time.Duration;

public class Main {
    public static void main(String[] args) {
        System.out.println("Учебные задержки моделируют ожидание данных, включая загрузку шаблона перед сборкой карточки.");
        WorkflowDemo demo = new WorkflowDemo();
        try {
            demo.run("Успех", Duration.ofSeconds(2), 80, 120, 60, false);
            demo.run("Общий timeout", Duration.ofMillis(180), 100, 100, 150, false);
            demo.run("Ошибка загрузки", Duration.ofSeconds(2), 30, 1000, 60, true);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Родительская операция прервана, флаг восстановлен.");
        }
        System.out.println("Один deadline отсчитывается через System.nanoTime. Перед запуском и ожиданием каждой стадии берётся остаток, полный бюджет заново не выдаётся.");
        System.out.println("Deadline ограничивает полезное ожидание. Очистка после cancel(true) может выйти за этот срок: ExecutorService.close ждёт фактического завершения задач.");
        System.out.println("isDone и isCancelled не доказывают завершение тела задачи. Если задача игнорирует interruption, принудительно и безопасно остановить её нельзя.");
        System.out.println("Structured concurrency связывает время жизни подзадач с родительской операцией: помогает организовать общий deadline, отмену, передачу ошибок и ожидание всех дочерних задач. Здесь этот порядок реализован вручную без preview API.");
    }
}
