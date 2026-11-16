package lab4.task13;

public class Main {
    public static void main(String[] args) {
        System.out.println("Статус | Места | Пререквизит | Повтор | Решение");
        System.out.println("CLOSED | - | - | - | COURSE_CLOSED");
        System.out.println("OPEN | - | - | да | ALREADY_APPLIED");
        System.out.println("OPEN | нет | - | нет | NO_SEATS");
        System.out.println("OPEN | да | нет | нет | PREREQUISITE_REQUIRED");
        System.out.println("OPEN | да | да | нет | ACCEPTED");
        System.out.println("Прочерк означает, что значение уже не влияет на решение.");
        System.out.println("Пример: " + Enrollment.decide(Status.OPEN, true, true, false));
    }
}

enum Status { OPEN, CLOSED }
enum Decision { COURSE_CLOSED, ALREADY_APPLIED, NO_SEATS, PREREQUISITE_REQUIRED, ACCEPTED }

class Enrollment {
    static Decision decide(Status status, boolean hasSeats, boolean prerequisitePassed, boolean repeated) {
        if (status == Status.CLOSED) {
            return Decision.COURSE_CLOSED;
        }
        if (repeated) {
            return Decision.ALREADY_APPLIED;
        }
        if (!hasSeats) {
            return Decision.NO_SEATS;
        }
        if (!prerequisitePassed) {
            return Decision.PREREQUISITE_REQUIRED;
        }
        return Decision.ACCEPTED;
    }
}
