import java.util.ArrayList;

public class Account {
    static ArrayList<String> usernames = new ArrayList<>();
    static ArrayList<String> passwords = new ArrayList<>();
    static ArrayList<String> roles = new ArrayList<>();
    static ArrayList<String> employeeIds = new ArrayList<>();

    public static String getRole(String username) {
        int index = usernames.indexOf(username);
        return index == -1 ? "" : roles.get(index);
    }

    public static String getEmployeeId(String username) {
        int index = usernames.indexOf(username);
        return index == -1 ? "" : employeeIds.get(index);
    }
}
