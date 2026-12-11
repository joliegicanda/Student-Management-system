# Student Management System (JDBC + DAO)

University Student Management System built in three labs:
OOP design -> PostgreSQL persistence with JDBC and the DAO pattern -> console application.

## Usage

### Database setup
1. Create the database: `createdb sms`
2. Create the tables: `psql -d sms -f sql/schema.sql`
3. (Optional) load demo rows: `psql -d sms -f sql/sample_data.sql`
4. Copy `db.properties.example` to `db.properties` and enter **your own** user and password.
   `db.properties` is git-ignored, so the password is never committed.
   (You can also set the environment variables `DB_URL`, `DB_USER`, `DB_PASSWORD`.)

### Run
Everything starts from one class, `Main`:

```
mvn compile exec:java
```

Menu: **1** Lab 1 demo (no database), **2** Lab 2 JDBC + DAO demo, **3** Lab 3 University console application.
(In an IDE, simply run the `Main` class. Without Maven: `javac -d out $(find src -name "*.java")`
then `java -cp out:postgresql-42.7.4.jar Main`.)

## Project structure
```
sql/
  schema.sql, sample_data.sql          Lab 2: PostgreSQL schema and demo data
src/main/java/
  Main.java   single entry point (menu)
  lab1/  Person, Student (abstract), UndergraduateStudent, GraduateStudent,
         Instructor, Course, UniversityRegistry (collections), Lab1Demo
  lab2/  DBConnection, Lab2Demo
  lab2/dao/  Dao<T>, StudentDAO, CourseDAO, EnrollmentDAO (JOIN query)
  lab3/  ConsoleApp, UniversityService (validation + error translation)
  lab3/exception/  UniversityException and its subclasses
```
