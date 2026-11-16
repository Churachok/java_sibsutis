package lab3.task13;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Notification> notifications = List.of(
            new Notification(new EmailSender("anna@example.com"), "Основы Java"),
            new Notification(new EmailSender("ivan@example.com"), "Основы SQL"),
            new Notification(new SmsSender("+70000000000"), "Занятие завтра")
        );

        for (Notification notification : notifications) {
            notification.send();
        }
        System.out.println("Email и SMS оформляют сообщения по-разному, поэтому это реализации интерфейса.");
        System.out.println("Другой адрес или текст — параметры, для них новый класс не нужен.");
    }
}

record Notification(NotificationSender sender, String message) {
    void send() {
        sender.send(message);
    }
}

interface NotificationSender {
    void send(String message);
}

record EmailSender(String address) implements NotificationSender {
    @Override
    public void send(String message) {
        System.out.println("Письмо для " + address + "\nТема: Новости CourseHub\n" + message);
    }
}

record SmsSender(String phone) implements NotificationSender {
    @Override
    public void send(String message) {
        System.out.println("SMS для " + phone + ": " + message);
    }
}
