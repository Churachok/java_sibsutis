package lab4.task14;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImporterTest {
    @Test
    void malformedRecordWinsAndCloseFailureIsSuppressed() throws IOException {
        Importer importer = new Importer();
        importer.load(new StringReader("JAVA-100;Введение\n"));
        IOException closeFailure = new IOException("Ошибка закрытия");
        ExampleReader reader = new ExampleReader("SQL-101;Основы SQL\nJAVA-101;Java\nошибка\nWEB-101;Web\n", closeFailure);

        MalformedRecord error = assertThrows(MalformedRecord.class, () -> importer.load(reader));

        assertEquals(2, error.processed());
        assertArrayEquals(new Throwable[]{closeFailure}, error.getSuppressed());
        assertEquals(1, reader.closeCalls);
        assertEquals(List.of(new Course("JAVA-100", "Введение")), importer.courses());
    }

    @Test
    void closeFailureAlonePreventsPublication() {
        Importer importer = new Importer();
        IOException closeFailure = new IOException("Ошибка закрытия");
        ExampleReader reader = new ExampleReader("SQL-101;SQL\n", closeFailure);

        assertSame(closeFailure, assertThrows(IOException.class, () -> importer.load(reader)));
        assertEquals(1, reader.closeCalls);
        assertTrue(importer.courses().isEmpty());
    }

    @Test
    void successfulImportClosesReaderAndPublishesAllRecords() throws IOException {
        Importer importer = new Importer();
        ExampleReader reader = new ExampleReader("JAVA-101;Java\nSQL-101;SQL\n", null);

        assertEquals(2, importer.load(reader));
        assertEquals(1, reader.closeCalls);
        assertEquals(List.of(new Course("JAVA-101", "Java"), new Course("SQL-101", "SQL")), importer.courses());
    }

    private static class ExampleReader extends Reader {
        private final StringReader source;
        private final IOException closeFailure;
        private int closeCalls;

        ExampleReader(String text, IOException closeFailure) {
            source = new StringReader(text);
            this.closeFailure = closeFailure;
        }

        public int read(char[] buffer, int offset, int length) throws IOException {
            return source.read(buffer, offset, length);
        }

        public void close() throws IOException {
            closeCalls++;
            source.close();
            if (closeFailure != null) {
                throw closeFailure;
            }
        }
    }
}
