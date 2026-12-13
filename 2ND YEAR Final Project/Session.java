public class Session {
    public static String currentUser = "";

    public static boolean isAdmin() {
        return currentUser.equalsIgnoreCase("admin");
    }
}
