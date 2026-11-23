package lab10.task5;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException, InterruptedException, java.util.concurrent.ExecutionException {
        String mode = args.length > 0 ? args[0] : "compare";
        int count = args.length > 1 ? Integer.parseInt(args[1]) : 2000;
        int waitMillis = args.length > 2 ? Integer.parseInt(args[2]) : 100;
        int poolSize = args.length > 3 ? Integer.parseInt(args[3]) : 64;
        if (args.length > 4 || count < 1 || waitMillis < 1 || poolSize < 1
                || !(mode.equals("compare") || mode.equals("platform") || mode.equals("virtual"))) {
            throw new IllegalArgumentException("Параметры: [compare|platform|virtual] [число задач > 0] [ожидание мс > 0] [размер platform-пула > 0]");
        }
        if (!mode.equals("compare")) {
            new BlockingExperiment().run(mode, count, waitMillis, poolSize).print();
            return;
        }
        System.out.println("Одинаковые блокирующие задачи: " + count + ", ожидание=" + waitMillis + " мс, platform-пул=" + poolSize);
        System.out.println("Каждый вариант запускается в отдельной JVM: -Xms32m -Xmx256m -XX:ActiveProcessorCount=4. Прогрев: 128 задач по 2 мс.");
        ExperimentLauncher launcher = new ExperimentLauncher();
        for (String variant : new String[] { "platform", "virtual" }) { launcher.run(variant, count, waitMillis, poolSize); }
        System.out.println("sleep моделирует только блокирующее ожидание, не CPU-работу. При platform-пуле ожидания идут партиями, virtual threads позволяют ждать многим задачам одновременно.");
        System.out.println("ThreadMXBean учитывает только platform threads, включая carrier и служебные потоки. Пик активных задач считается отдельно.");
        System.out.println("Heap и RSS снимаются примерно раз в 10 мс, RSS доступен на Linux. Heap не включает нативные стеки, RSS отражает весь процесс; пиковые значения приблизительны.");
        System.out.println("Мониторинг тоже потребляет CPU и память; эти расходы входят в измерения.");
        System.out.println("Это учебное наблюдение: JIT, GC, ОС и порядок запусков влияют на результат. Полноценный benchmark требует повторных forks, прогрева, смены порядка и статистики.");
    }
}
