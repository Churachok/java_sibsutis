package lab9.task5;

public class Main {
    public static void main(String[] args) throws Exception {
        RaceExperiment experiment = new RaceExperiment();
        try (experiment) {
            RaceOutcome result = experiment.run();
            System.out.println("Мест было: 1, успешных заявок: " + result.successfulReservations());
            System.out.println("Остаток: " + result.remaining() + ". Оба потока записали результат 1 - 1.");
        }
        System.out.println("Executor завершён: " + experiment.isTerminated());
        System.out.println("CountDownLatch собирает потоки перед стартом, CyclicBarrier останавливает оба после чтения одного места.");
        System.out.println("Гонка воспроизводится без Thread.sleep. JUnit повторяет сценарий 20 раз, задаёт timeout и закрывает executor в try-with-resources.");
    }
}
