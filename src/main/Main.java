package main;
 
import java.awt.EventQueue;
 
import telas.TelaLogin;
 
public class Main {
 
	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				new TelaLogin().setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}
 