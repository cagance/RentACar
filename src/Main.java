import ui.UserUI;
import util.MyDbConnection;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
            MyDbConnection connection = new MyDbConnection();
            connection.getConnection();

            UserUI.ui();
    }
}