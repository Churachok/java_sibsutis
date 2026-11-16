package lab6.task13;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        List<CourseTitle> titles = List.of(new CourseTitle("  Java\tдля начинающих  "),
            new CourseTitle("JAVA   ДЛЯ начинающих"), new CourseTitle("Базы данных"));

        Map<String, List<CourseTitle>> index = new LinkedHashMap<>();
        for (CourseTitle title : titles) {
            index.computeIfAbsent(title.searchKey(), key -> new ArrayList<>()).add(title);
        }

        String query = " java для НАЧИНАЮЩИХ ";
        List<CourseTitle> found = index.getOrDefault(CourseTitle.normalize(query), List.of());
        System.out.println("Ключ поиска: " + CourseTitle.normalize(query));
        for (CourseTitle title : found) {
            System.out.println("Исходное название: [" + title.display() + "]");
        }
        System.out.println("Разные исходные строки совпали по ключу и обе остались в результатах.");
    }
}

record CourseTitle(String display) {
    String searchKey() {
        return normalize(display);
    }

    static String normalize(String value) {
        return value.strip().replaceAll("\\p{javaWhitespace}+", " ").toLowerCase(Locale.ROOT);
    }
}
