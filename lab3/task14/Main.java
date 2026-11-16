package lab3.task14;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<CourseFormat> formats = List.of(new Online(), new Classroom(), new Hybrid());
        List<Payment> payments = List.of(new Free(), new Fixed(1500), new Subscription(500));

        for (CourseFormat format : formats) {
            for (Payment payment : payments) {
                new Course("Java", format, payment).show();
            }
        }

        new Course("Java", new Recorded(), new Fixed(800)).show();
        new Course("SQL", new Online(), new Installments(400, 3)).show();
        new Course("Java", new Recorded(), new Installments(400, 3)).show();
        System.out.println("Новые компоненты Recorded и Installments подключаются через конструктор Course.");
    }
}

record Course(String title, CourseFormat format, Payment payment) {
    void show() {
        System.out.println(title + " — " + format.description() + ", " + payment.description());
    }
}

interface CourseFormat {
    String description();
}

class Online implements CourseFormat {
    public String description() {
        return "прямой эфир";
    }
}

class Classroom implements CourseFormat {
    public String description() {
        return "в аудитории";
    }
}

class Hybrid implements CourseFormat {
    public String description() {
        return "аудитория и прямой эфир";
    }
}

class Recorded implements CourseFormat {
    public String description() {
        return "уроки в записи";
    }
}

interface Payment {
    String description();
}

class Free implements Payment {
    public String description() {
        return "бесплатно";
    }
}

record Fixed(int rubles) implements Payment {
    public String description() {
        return rubles + " руб. один раз";
    }
}

record Subscription(int rublesPerMonth) implements Payment {
    public String description() {
        return rublesPerMonth + " руб. в месяц";
    }
}

record Installments(int rublesPerPayment, int payments) implements Payment {
    public String description() {
        return payments + " платежа по " + rublesPerPayment + " руб.";
    }
}
