package lab9.task4;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        List<List<Application>> batches = new ArrayList<>();
        for (int producer = 0; producer < 3; producer++) {
            List<Application> batch = new ArrayList<>();
            for (int i = 1; i <= 20; i++) {
                int id = producer * 20 + i;
                batch.add(new Application(id, "Студент-" + id, "JAVA-101"));
            }
            batches.add(batch);
        }
        int processors = Runtime.getRuntime().availableProcessors();
        int consumers = Math.max(1, Math.min(processors, 4));
        System.out.println("CPU-bound обработка: доступно CPU " + processors + ", consumers " + consumers);
        System.out.println("Для короткого примера consumers ограничены четырьмя; для длительных вычислений их число выбирают около количества доступных ядер.");
        System.out.println("Пул: " + (batches.size() + consumers)
            + " потоков, включая отдельные места для трёх producers, которые могут блокироваться на put.");
        for (BackendType type : BackendType.values()) {
            CpuApplicationHandler handler = new CpuApplicationHandler();
            PipelineReport report = new QueuePipeline(type)
                .run(batches, consumers, 4, Duration.ofSeconds(5), handler);
            System.out.println(type + ": " + report);
            if (report.produced() != 60 || report.processed() != 60 || handler.snapshot().size() != 60) {
                throw new AssertionError("Заявки потеряны или обработаны повторно");
            }
        }
        System.out.println("ArrayBlockingQueue ёмкостью 4 блокирует put при заполнении: producers замедляются вслед за consumers, это backpressure.");
        System.out.println("take ждёт заявку без busy waiting. После завершения всех producers отправляется по одному StopSignal на consumer.");
        System.out.println("При ошибке или timeout задачи отменяются с interrupt; пул проходит shutdown, ограниченное ожидание и при необходимости shutdownNow.");
    }
}
