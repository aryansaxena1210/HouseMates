package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Simple Hello World Controller to display the string returned
 *
 * @author Vivek Bengre
 */

@RestController
class WelcomeController {
    private static void saveIdentity(String name, String address, String studentId) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("people.txt", true))) {
            writer.write(studentId + "," + name + "," + address);
            writer.newLine();
            System.out.println("Student saved successfully!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void removeStudentById(String targetId) {
        File inputFile = new File("people.txt");
        File tempFile = new File("temp.txt");

        List<String[]> students = new ArrayList<>();

        // Step 1: Read and filter
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3 && !parts[2].equals(targetId)) {
                    students.add(parts); // Keep only students that aren't being removed
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Step 2: Rewrite with updated IDs
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
            int idCounter = 1;
            for (String[] student : students) {
                String newId = String.format("ID%03d", idCounter++);
                writer.write(student[0] + "," + student[1] + "," + newId);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Step 3: Replace old file with updated file
        if (inputFile.delete()) {
            tempFile.renameTo(inputFile);
            System.out.println("Student removed and IDs updated.");
        } else {
            System.out.println("Failed to remove student.");
        }
    }

    private static void findStudentById(String searchId) {
        try (BufferedReader reader = new BufferedReader(new FileReader("people.txt"))) {
            String line;
            boolean found = false;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3 && parts[0].equals(searchId)) {
                    System.out.println("Student Found:");
                    System.out.println("Name: " + parts[0]);
                    System.out.println("Address: " + parts[1]);
                    System.out.println("ID: " + parts[2]);
                    found = true;
                    break;
                }
            }
            if (!found) {
                System.out.println("Student with ID " + searchId + " not found.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 309";
    }

    @GetMapping("/addperson"+"/{name}"+"/{address}"+"/{sID}")
    public String addperson(@PathVariable String name, @PathVariable String address,  @PathVariable String sID) {
        saveIdentity(name, address, sID);
    }

    @GetMapping("/removeperson"+"/{sID}")
    public String removeperson(@PathVariable String sID) {

    }

}
