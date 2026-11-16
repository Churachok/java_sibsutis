package lab3.task15;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Application anna = new Application(true, 1, 19, true, false, false);
        Application ivan = new Application(true, 1, 20, false, false, true);
        Application olga = new Application(true, 0, 17, false, true, false);
        Application peter = new Application(true, 1, 20, false, false, false);

        Rule prerequisite = new PrerequisiteRule();
        Rule permission = new TeacherPermissionRule();
        System.out.println("Одна заявка через PrerequisiteRule: " + prerequisite.check(ivan));
        System.out.println("Та же заявка через TeacherPermissionRule: " + permission.check(ivan));

        Rule rules = new AllOf(List.of(new OpenCourseRule(), new SeatsRule(), new MinimumAgeRule(18),
            new FirstApplicationRule(), new AnyOf(List.of(prerequisite, permission))));
        EnrollmentService service = new EnrollmentService(rules);
        show("Анна", service.enroll(anna));
        show("Иван", service.enroll(ivan));
        show("Ольга", service.enroll(olga));
        show("Пётр", service.enroll(peter));
    }

    static void show(String student, Decision decision) {
        String text = switch (decision) {
            case Allowed allowed -> "зачислен";
            case Rejected rejected -> "отказ: " + rejected.reasons();
        };
        System.out.println(student + " — " + text);
    }
}

record Application(boolean open, int seats, int age, boolean prerequisitePassed,
                   boolean alreadyApplied, boolean teacherPermission) {}

enum Reason { COURSE_CLOSED, NO_SEATS, TOO_YOUNG, ALREADY_APPLIED, PREREQUISITE, NO_PERMISSION }

sealed interface Decision permits Allowed, Rejected {}
record Allowed() implements Decision {}

record Rejected(List<Reason> reasons) implements Decision {
    Rejected {
        reasons = List.copyOf(reasons);
        if (reasons.isEmpty()) {
            throw new IllegalArgumentException("Нужна причина отказа");
        }
    }

    Rejected(Reason reason) {
        this(List.of(reason));
    }
}

interface Rule {
    Decision check(Application application);
}

class OpenCourseRule implements Rule {
    public Decision check(Application application) {
        return application.open() ? new Allowed() : new Rejected(Reason.COURSE_CLOSED);
    }
}

class SeatsRule implements Rule {
    public Decision check(Application application) {
        return application.seats() > 0 ? new Allowed() : new Rejected(Reason.NO_SEATS);
    }
}

record MinimumAgeRule(int minAge) implements Rule {
    public Decision check(Application application) {
        return application.age() >= minAge ? new Allowed() : new Rejected(Reason.TOO_YOUNG);
    }
}

class FirstApplicationRule implements Rule {
    public Decision check(Application application) {
        return application.alreadyApplied() ? new Rejected(Reason.ALREADY_APPLIED) : new Allowed();
    }
}

class PrerequisiteRule implements Rule {
    public Decision check(Application application) {
        return application.prerequisitePassed() ? new Allowed() : new Rejected(Reason.PREREQUISITE);
    }
}

class TeacherPermissionRule implements Rule {
    public Decision check(Application application) {
        return application.teacherPermission() ? new Allowed() : new Rejected(Reason.NO_PERMISSION);
    }
}

record AllOf(List<Rule> rules) implements Rule {
    AllOf {
        rules = List.copyOf(rules);
    }

    public Decision check(Application application) {
        List<Reason> reasons = new ArrayList<>();
        for (Rule rule : rules) {
            if (rule.check(application) instanceof Rejected rejected) {
                reasons.addAll(rejected.reasons());
            }
        }
        return reasons.isEmpty() ? new Allowed() : new Rejected(reasons);
    }
}

record AnyOf(List<Rule> rules) implements Rule {
    AnyOf {
        rules = List.copyOf(rules);
        if (rules.isEmpty()) {
            throw new IllegalArgumentException("Нужна хотя бы одна альтернатива");
        }
    }

    public Decision check(Application application) {
        List<Reason> reasons = new ArrayList<>();
        for (Rule rule : rules) {
            switch (rule.check(application)) {
                case Allowed allowed -> { return allowed; }
                case Rejected rejected -> reasons.addAll(rejected.reasons());
            }
        }
        return new Rejected(reasons);
    }
}

record EnrollmentService(Rule rule) {
    Decision enroll(Application application) {
        return rule.check(application);
    }
}
