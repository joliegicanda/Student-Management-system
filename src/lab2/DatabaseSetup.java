package lab2;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseSetup {

    private static final String CREATE_STUDENTS = """
            CREATE TABLE IF NOT EXISTS students (
                id    SERIAL       PRIMARY KEY,
                name  VARCHAR(100) NOT NULL,
                email VARCHAR(100) NOT NULL UNIQUE,
                level VARCHAR(15)  NOT NULL CHECK (level IN ('UNDERGRADUATE', 'GRADUATE'))
            )""";

    private static final String CREATE_COURSES = """
            CREATE TABLE IF NOT EXISTS courses (
                id              SERIAL       PRIMARY KEY,
                code            VARCHAR(20)  NOT NULL UNIQUE,
                title           VARCHAR(100) NOT NULL,
                credits         INT          NOT NULL CHECK (credits > 0),
                instructor_name VARCHAR(100)
            )""";

    private static final String CREATE_ENROLLMENTS = """
            CREATE TABLE IF NOT EXISTS enrollments (
                id         SERIAL       PRIMARY KEY,
                student_id INT          NOT NULL REFERENCES students(id) ON DELETE CASCADE,
                course_id  INT          NOT NULL REFERENCES courses(id)  ON DELETE CASCADE,
                grade      NUMERIC(5,2) CHECK (grade BETWEEN 0 AND 100),
                UNIQUE (student_id, course_id)
            )""";

    private static final String CREATE_INDEX =
            "CREATE INDEX IF NOT EXISTS idx_enrollments_course ON enrollments(course_id)";

    private static final String SAMPLE_STUDENTS = """
            INSERT INTO students (name, email, level) VALUES
                ('Ayanda Nkosi',  'ayanda@uni.edu', 'UNDERGRADUATE'),
                ('Ben Carter',    'ben@uni.edu',    'GRADUATE'),
                ('Chloe Dlamini', 'chloe@uni.edu',  'UNDERGRADUATE')
            ON CONFLICT DO NOTHING""";

    private static final String SAMPLE_COURSES = """
            INSERT INTO courses (code, title, credits, instructor_name) VALUES
                ('CS101', 'Java Programming', 4, 'Dr. Smith'),
                ('CS201', 'Databases',        3, 'Prof. Naidoo'),
                ('CS301', 'Algorithms',       3, 'Dr. Smith')
            ON CONFLICT DO NOTHING""";

    private static final String SAMPLE_ENROLLMENTS = """
            INSERT INTO enrollments (student_id, course_id, grade)
            SELECT s.id, c.id, v.grade
            FROM (VALUES ('ayanda@uni.edu', 'CS101', 85.0),
                         ('ayanda@uni.edu', 'CS201', 72.0),
                         ('ben@uni.edu',    'CS201', 85.0),
                         ('ben@uni.edu',    'CS301', NULL)) AS v(email, code, grade)
            JOIN students s ON s.email = v.email
            JOIN courses  c ON c.code  = v.code
            ON CONFLICT DO NOTHING""";

    private DatabaseSetup() { }

    public static void createTables() throws SQLException {
        run(CREATE_STUDENTS, CREATE_COURSES, CREATE_ENROLLMENTS, CREATE_INDEX);
    }

    public static void insertSampleData() throws SQLException {
        createTables();
        run(SAMPLE_STUDENTS, SAMPLE_COURSES, SAMPLE_ENROLLMENTS);
    }

    private static void run(String... statements) throws SQLException {
        try (Connection c = DBConnection.get(); Statement st = c.createStatement()) {
            for (String sql : statements) st.execute(sql);
        }
    }
}