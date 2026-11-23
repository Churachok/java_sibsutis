package lab10.task2;

import java.util.function.Consumer;

public final class CoursePrinter implements Consumer<String> {
    private final StageLogger logger;

    public CoursePrinter(StageLogger logger) { this.logger = logger; }

    @Override
    public void accept(String card) {
        logger.print("thenAccept: вывод карточки");
        System.out.println(card);
    }
}
