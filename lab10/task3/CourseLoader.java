package lab10.task3;

import java.io.IOException;

public final class CourseLoader {
    public Course load(int id) throws IOException, InterruptedException {
        long delay = switch (id) { case 1 -> 210; case 2 -> 140; case 3 -> 70; default -> 30; };
        Thread.sleep(delay);
        String title = switch (id) { case 1 -> "Java"; case 2 -> "SQL"; case 3 -> "Streams"; default -> null; };
        if (title == null) { throw new IOException("Курс " + id + " не найден"); }
        System.out.println("Учебная загрузка завершена: " + id);
        return new Course(id, title);
    }
}
