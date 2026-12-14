import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

public class EmployeeSystems {
    public static void main(String[] args) {
        applyDesign();
        Login.showLogin();
    }

    private static void applyDesign() {
        Color background = new Color(244, 246, 248);
        Color foreground = new Color(48, 61, 75);
        Color accent = new Color(79, 125, 137);

        UIManager.put("Panel.background", background);
        UIManager.put("OptionPane.background", background);
        UIManager.put("Label.foreground", foreground);
        UIManager.put("Button.background", accent);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font("SansSerif", Font.BOLD, 13));
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", foreground);
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("PasswordField.foreground", foreground);
        UIManager.put("TextArea.background", Color.WHITE);
        UIManager.put("TextArea.foreground", foreground);
        UIManager.put("List.background", Color.WHITE);
        UIManager.put("List.foreground", foreground);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", foreground);
        UIManager.put("Table.selectionBackground", new Color(211, 228, 232));
        UIManager.put("Table.selectionForeground", foreground);
    }
}
