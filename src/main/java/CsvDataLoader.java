import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CsvDataLoader {

    public List<Person> loadPeopleFromCsv(String csvFilePath) throws IOException {
        List<Person> people = new ArrayList<>();
        Map<String, Department> departmentMap = new HashMap<>();
        int departmentIdCounter = 1;

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        try (InputStream in = getClass().getClassLoader().getResourceAsStream(csvFilePath);
             BufferedReader reader = in == null ? null :
                     new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {

            if (reader == null) {
                throw new FileNotFoundException("File not found: " + csvFilePath);
            }

            String line;
            int lineNumber = 0;
            boolean isHeader = true;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] fields = line.split(";", -1);

                if (fields.length < 6) {
                    System.err.println("Line " + lineNumber + " has only " + fields.length + " fields");
                    continue;
                }

                try {
                    int id = Integer.parseInt(fields[0].trim());
                    String name = fields[1].trim();
                    String gender = fields[2].trim();
                    String birthDateStr = fields[3].trim();
                    String deptCode = fields[4].trim();
                    String salaryStr = fields[5].trim();

                    LocalDate birthDate;
                    try {
                        String[] dateParts = birthDateStr.split("\\.");
                        int day = Integer.parseInt(dateParts[0]);
                        int month = Integer.parseInt(dateParts[1]);
                        int year = Integer.parseInt(dateParts[2]);
                        birthDate = LocalDate.of(year, month, day);
                    } catch (Exception e) {
                        birthDate = LocalDate.now();
                        System.err.println("Date parse error on line " + lineNumber + ": " + birthDateStr);
                    }

                    String deptName = "Отдел " + deptCode;
                    Department department = departmentMap.get(deptName);
                    if (department == null) {
                        department = new Department(departmentIdCounter++, deptName);
                        departmentMap.put(deptName, department);
                    }

                    double salary = 0;
                    try {
                        salary = Double.parseDouble(salaryStr.replace(",", "."));
                    } catch (NumberFormatException e) {
                        System.err.println("Salary parse error on line " + lineNumber + ": " + salaryStr);
                    }

                    Person person = new Person(id, name, gender, department, salary, birthDate);
                    people.add(person);

                } catch (Exception e) {
                    System.err.println("Error on line " + lineNumber + ": " + e.getMessage());
                    System.err.println("Line content: " + line);
                }

                if (lineNumber % 1000 == 0) {
                    System.out.println("Processed " + lineNumber + " lines...");
                }
            }

            System.out.println("Total: " + lineNumber + " lines processed, " +
                    people.size() + " valid records loaded");

        } catch (Exception e) {
            throw new IOException("Error loading CSV", e);
        }

        return people;
    }
}