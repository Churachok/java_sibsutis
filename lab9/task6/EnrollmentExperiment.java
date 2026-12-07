package lab9.task6;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class EnrollmentExperiment {
    public EnrollmentReport run(CourseEnrollment course, List<String> applicants) throws Exception {
        if (applicants.isEmpty()) {
            return new EnrollmentReport(0, 0, 0, course.snapshot());
        }
        int workers = Math.min(applicants.size(), 8);
        ExecutorService executor = Executors.newFixedThreadPool(workers,
            Thread.ofPlatform().name("enrollment-", 1).factory());
        CountDownLatch ready = new CountDownLatch(workers);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<EnrollmentDecision>> tasks = new ArrayList<>();
        try {
            for (String student : applicants) {
                tasks.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    return course.enroll(student);
                }));
            }
            if (!ready.await(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Потоки записи не запустились");
            }
            start.countDown();
            int enrolled = 0;
            int duplicates = 0;
            int rejected = 0;
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            for (Future<EnrollmentDecision> task : tasks) {
                switch (task.get(Math.max(1, deadline - System.nanoTime()), TimeUnit.NANOSECONDS)) {
                    case ENROLLED -> enrolled++;
                    case ALREADY_ENROLLED -> duplicates++;
                    case NO_SEATS -> rejected++;
                }
            }
            return new EnrollmentReport(enrolled, duplicates, rejected, course.snapshot());
        } finally {
            start.countDown();
            tasks.forEach(task -> task.cancel(true));
            executor.shutdownNow();
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Потоки записи не завершились");
            }
        }
    }
}
