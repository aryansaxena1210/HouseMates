package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;

import java.util.List;
import java.util.ArrayList;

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

    private static String findStudentById(String searchId) {
        try (BufferedReader reader = new BufferedReader(new FileReader("people.txt"))) {
            String person = "";
            String line;
            boolean found = false;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3 && parts[0].equals(searchId)) {
                    person+=("<br>Student Found:");
                    person+=("<br>Name: " + parts[1]);
                    person+=("<br>Address: " + parts[2]);
                    person+=("<br>ID: " + parts[0]);
                    found = true;
                    return person;
                }
            }
            if (!found) {
                return ("Student with ID " + searchId + " not found.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ("InternalError: Please report.");
    }

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 309";
    }

    @GetMapping("/addperson"+"/{name}"+"/{address}"+"/{sID}")
    public String addperson(@PathVariable String name, @PathVariable String address,  @PathVariable String sID) {
        saveIdentity(name, address, sID);
        return "Saved successfully!";
    }

    @GetMapping("/removeperson"+"/{sID}")
    public String removeperson(@PathVariable String sID) {
        removeStudentById(sID);
        return "Removed successfully!";
    }

    @GetMapping("/findID"+"/{sID}")
    public String findID(@PathVariable String sID) {
        return findStudentById(sID);
    }

}
