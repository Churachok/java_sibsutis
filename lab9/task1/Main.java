package lab9.task1;

public class Main {
    public static void main(String[] args) throws Exception {
        CounterExperiment experiment = new CounterExperiment();
        int workers = 4;
        int increments = 100;
        int detected = 0;
        for (int attempt = 0; attempt < 10; attempt++) {
            BarrierStep step = new BarrierStep(workers);
            int actual = experiment.run(new UnsafeCounter(step, step), workers, increments);
            if (actual < workers * increments) {
                detected++;
            }
            System.out.println("Гонка " + (attempt + 1) + ": ожидалось "
                + workers * increments + ", получено " + actual);
        }
        System.out.println("Потери обнаружены: " + detected + "/10. Барьеры задают одинаковое чтение перед записью.");
        System.out.println("counter++ состоит из чтения counter, вычисления +1 и записи нового значения.");
        for (Counter counter : new Counter[]{new SynchronizedMethodCounter(), new SynchronizedBlockCounter()}) {
            int actual = experiment.run(counter, workers, 10000);
            System.out.println(counter.getClass().getSimpleName() + ": " + actual + "/40000");
        }
        System.out.println("Инвариант: каждый завершённый increment увеличивает значение ровно на один, обновления не теряются.");
        System.out.println("Синхронизированный метод захватывает монитор this на весь метод.");
        System.out.println("Минимальный блок захватывает private final monitor только вокруг общего состояния; чтение использует тот же монитор.");
    }
}
