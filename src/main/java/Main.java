import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            CsvDataLoader dataLoader = new CsvDataLoader();

            List<Person> people = dataLoader.loadPeopleFromCsv("foreign_names.csv");

            System.out.println("Loaded " + people.size() + " records:");
            System.out.println("===***=========***=======***============***=======");

            for (Person person : people) {
                System.out.println(person);
            }

            System.out.println("\nStatistic:");
            System.out.println("Number of departments: " +
                    people.stream()
                            .map(Person::getDepartment)
                            .distinct()
                            .count());

            double averageSalary = people.stream()
                    .mapToDouble(Person::getSalary)
                    .average()
                    .orElse(0.0);
            System.out.println("Avg salary: " + averageSalary);

        } catch (IOException e) {
            System.err.println("Error in data loading: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
