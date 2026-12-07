package lab9.task3;

import java.util.List;
import java.util.UUID;

public class Main {
    public static void main(String[] args) throws Exception {
        SessionRegistry registry = new SessionRegistry();
        List<Session> sessions = new RegistryExperiment().openConcurrently(registry, "Анна", 100);
        Session first = sessions.getFirst();
        System.out.println("Обращений: " + sessions.size() + ", активных сессий: " + registry.snapshot().size());
        System.out.println("Все получили один объект: " + sessions.stream().allMatch(session -> session == first));
        System.out.println("Чужой token закрыл сессию: " + registry.close("Анна", UUID.randomUUID()));
        System.out.println("Правильный token закрыл сессию: " + registry.close("Анна", first.token()));
        Session reopened = registry.open("Анна");
        System.out.println("Старый token закрыл новую сессию: " + registry.close("Анна", first.token()));
        System.out.println("Новая сессия сохранена: " + registry.find("Анна").orElseThrow().equals(reopened));
        System.out.println("computeIfAbsent атомарно создаёт сессию при отсутствии ключа. Проверка containsKey с последующим put дала бы гонку.");
        System.out.println("remove(key, value) не позволяет старому запросу удалить заменённую сессию. Снимок неизменяем, при активных изменениях он слабосогласованный.");
    }
}
