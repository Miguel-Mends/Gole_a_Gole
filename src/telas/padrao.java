package telas;
import javax.swing.JPanel;
import javax.swing.JLabel;
import net.miginfocom.swing.MigLayout;
import java.awt.Font;
import javax.swing.JTextField;

public class padrao extends JPanel {

	private static final long serialVersionUID = 1L;

	/**
	 * Create the panel.
	 */
	public padrao() {
		setLayout(new MigLayout("", "[grow][][grow][][][grow]", "[grow][][][][][grow]"));
		
		JLabel lblNewLabel = new JLabel("Gole e Gole");
		lblNewLabel.setFont(new Font("Tahoma", Font.PLAIN, 20));
		add(lblNewLabel, "cell 1 2 4 1,alignx center");
		

	}

}