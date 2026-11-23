package lab10.task4;

import java.io.IOException;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws IOException, ExecutionException, TimeoutException {
        try {
            new ExecutorDemo().run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Главный поток прерван, флаг восстановлен.");
        }
        System.out.println("CPU-bound код считает простые числа без sleep. Пул по availableProcessors ограничивает число одновременно исполняемых вычислений числом доступных процессоров.");
        System.out.println("Blocking I/O вынесен в отдельный пул из 4 потоков: в примере не больше 4 чтений одновременно. В реальной системе размер зависит от задержки, нагрузки и лимита файлов или соединений.");
        System.out.println("Virtual-thread-per-task создаёт отдельный virtual thread на чтение. submit/get сохраняют прямолинейный код и обычные checked exceptions.");
        System.out.println("Virtual threads освобождают carrier при поддерживаемом блокирующем ожидании и позволяют обслуживать больше ожидающих задач. CPU-bound код по-прежнему занимает процессор, ускорения от virtual threads нет.");
    }
}
