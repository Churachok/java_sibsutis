package lab9.task2;

public class Main {
    public static void main(String[] args) throws Exception {
        WorkerExperiment experiment = new WorkerExperiment();
        System.out.println(experiment.run(new PlainStopWorker()));
        System.out.println(experiment.run(new VolatileStopWorker()));
        System.out.println("Обычный boolean не гарантирует видимость записи другому потоку. Сбой зависит от JVM и планировщика.");
        System.out.println("Успешная остановка plain-worker в одном запуске не доказывает корректность; interrupt используется для аварийной уборки.");
        System.out.println("Запись volatile happens-before последующего чтения этого флага: worker видит запрос остановки.");
        System.out.println("volatile counter: ожидалось 200, получено " + new VolatileCounterExperiment().run());
        System.out.println("volatile делает отдельные чтения и записи видимыми, но чтение + вычисление + запись всё ещё могут пересекаться.");
    }
}
