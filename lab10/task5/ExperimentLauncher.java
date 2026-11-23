package lab10.task5;

import java.io.IOException;
import java.nio.file.Path;

public final class ExperimentLauncher {
    public void run(String mode, int count, int waitMillis, int poolSize) throws IOException, InterruptedException {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process process = new ProcessBuilder(java, "-Xms32m", "-Xmx256m", "-XX:ActiveProcessorCount=4",
            "-cp", System.getProperty("java.class.path"), Main.class.getName(), mode,
            Integer.toString(count), Integer.toString(waitMillis), Integer.toString(poolSize)).inheritIO().start();
        try {
            int exitCode = process.waitFor();
            if (exitCode != 0) { throw new IOException("Эксперимент " + mode + " завершился с кодом " + exitCode); }
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
                process.onExit().join();
            }
        }
    }
}
