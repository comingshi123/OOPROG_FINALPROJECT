public class Session {
    public static String currentUser = "";

    public static boolean isAdmin() {
        return Account.getRole(currentUser).equals("ADMIN");
    }

    public static String getEmployeeId() {
        return Account.getEmployeeId(currentUser);
    }
}
