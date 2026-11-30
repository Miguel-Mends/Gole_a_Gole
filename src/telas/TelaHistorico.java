package telas;

import javax.swing.JPanel;
import net.miginfocom.swing.MigLayout;
import javax.swing.JLabel;

public class TelaHistorico extends JPanel {

	private static final long serialVersionUID = 1L;

	/**
	 * Create the panel.
	 */
	public TelaHistorico() {
		setLayout(new MigLayout("", "[grow][][][grow]", "[grow][][][grow]"));
		
		JLabel lblNewLabel = new JLabel("teste");
		add(lblNewLabel, "cell 1 1");

	}

}
