package telas;

import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;

import net.miginfocom.swing.MigLayout;

// Tela inicial: mostra o nome do sistema.
public class padrao extends JPanel {

	private static final long serialVersionUID = 1L;

	public padrao() {
		setLayout(new MigLayout("", "[grow][][grow][][][grow]", "[grow][][][][][grow]"));

		JLabel lblNome = new JLabel("Gole a Gole");
		lblNome.setFont(new Font("Tahoma", Font.PLAIN, 20));
		add(lblNome, "cell 1 2 4 1,alignx center");
	}
}