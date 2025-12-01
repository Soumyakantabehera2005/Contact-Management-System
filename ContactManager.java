import java.io.*;
import java.util.*;

public class ContactManager {
    private static final String DATA_FILE = "contacts.csv";
    private List<Contact> contacts = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);
    private int nextId = 1;

    public static void main(String[] args) {
        ContactManager app = new ContactManager();
        app.load();
        app.run();
        app.save();
        System.out.println("Goodbye!");
    }

    private void run() {
        while (true) {
            System.out.println("\nContact Manager - Menu");
            System.out.println("1. List contacts");
            System.out.println("2. Add contact");
            System.out.println("3. Edit contact");
            System.out.println("4. Delete contact");
            System.out.println("5. Search contacts");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");
            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1": listContacts(); break;
                case "2": addContact(); break;
                case "3": editContact(); break;
                case "4": deleteContact(); break;
                case "5": searchContacts(); break;
                case "6": return;
                default: System.out.println("Invalid option."); break;
            }
        }
    }

    private void listContacts() {
        if (contacts.isEmpty()) {
            System.out.println("No contacts found.");
            return;
        }
        System.out.printf("%-4s %-20s %-25s %-15s %-30s\n", "ID", "Name", "Email", "Phone", "Address");
        System.out.println(String.join("", Collections.nCopies(100, "-")));
        for (Contact c : contacts) {
            System.out.printf("%-4d %-20s %-25s %-15s %-30s\n", c.getId(), truncate(c.getName(),20), truncate(c.getEmail(),25), truncate(c.getPhone(),15), truncate(c.getAddress(),30));
        }
    }

    private void addContact() {
        System.out.print("Name: "); String name = scanner.nextLine().trim();
        System.out.print("Email: "); String email = scanner.nextLine().trim();
        System.out.print("Phone: "); String phone = scanner.nextLine().trim();
        System.out.print("Address: "); String address = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name is required.");
            return;
        }
        Contact c = new Contact(nextId++, name, email, phone, address);
        contacts.add(c);
        System.out.println("Contact added.");
    }

    private void editContact() {
        System.out.print("Enter contact ID to edit: ");
        String s = scanner.nextLine().trim();
        int id = parseInt(s);
        if (id < 0) { System.out.println("Invalid ID."); return; }
        Contact c = findById(id);
        if (c == null) { System.out.println("Contact not found."); return; }
        System.out.println("Leave blank to keep current value.");
        System.out.println("Current Name: " + c.getName());
        System.out.print("New Name: "); String name = scanner.nextLine().trim();
        System.out.println("Current Email: " + c.getEmail());
        System.out.print("New Email: "); String email = scanner.nextLine().trim();
        System.out.println("Current Phone: " + c.getPhone());
        System.out.print("New Phone: "); String phone = scanner.nextLine().trim();
        System.out.println("Current Address: " + c.getAddress());
        System.out.print("New Address: "); String address = scanner.nextLine().trim();
        if (!name.isEmpty()) c.setName(name);
        if (!email.isEmpty()) c.setEmail(email);
        if (!phone.isEmpty()) c.setPhone(phone);
        if (!address.isEmpty()) c.setAddress(address);
        System.out.println("Contact updated.");
    }

    private void deleteContact() {
        System.out.print("Enter contact ID to delete: ");
        String s = scanner.nextLine().trim();
        int id = parseInt(s);
        if (id < 0) { System.out.println("Invalid ID."); return; }
        Contact c = findById(id);
        if (c == null) { System.out.println("Contact not found."); return; }
        System.out.print("Are you sure? (y/N): ");
        String y = scanner.nextLine().trim().toLowerCase();
        if (y.equals("y") || y.equals("yes")) {
            contacts.remove(c);
            System.out.println("Contact deleted.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void searchContacts() {
        System.out.print("Search query: ");
        String q = scanner.nextLine().trim().toLowerCase();
        List<Contact> found = new ArrayList<>();
        for (Contact c : contacts) {
            if (c.getName().toLowerCase().contains(q) || c.getEmail().toLowerCase().contains(q) || c.getPhone().toLowerCase().contains(q)) {
                found.add(c);
            }
        }
        if (found.isEmpty()) {
            System.out.println("No matches.");
            return;
        }
        System.out.printf("%-4s %-20s %-25s %-15s %-30s\n", "ID", "Name", "Email", "Phone", "Address");
        System.out.println(String.join("", Collections.nCopies(100, "-")));
        for (Contact c : found) {
            System.out.printf("%-4d %-20s %-25s %-15s %-30s\n", c.getId(), truncate(c.getName(),20), truncate(c.getEmail(),25), truncate(c.getPhone(),15), truncate(c.getAddress(),30));
        }
    }

    private Contact findById(int id) {
        for (Contact c : contacts) if (c.getId() == id) return c;
        return null;
    }

    private int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return -1; }
    }

    private String truncate(String s, int len) {
        if (s == null) return "";
        return s.length() <= len ? s : s.substring(0, len-3) + "...";
    }

    // Persistence: simple CSV file
    private void load() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Contact c = Contact.fromCSV(line);
                contacts.add(c);
                if (c.getId() >= nextId) nextId = c.getId() + 1;
            }
        } catch (Exception e) {
            System.out.println("Failed to load data: " + e.getMessage());
        }
    }

    private void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Contact c : contacts) {
                pw.println(c.toString());
            }
        } catch (Exception e) {
            System.out.println("Failed to save data: " + e.getMessage());
        }
    }
}
