package telas;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import dao.CervejaDAO;
import model.Cerveja;
import model.Usuario;
import net.miginfocom.swing.MigLayout;

public class TelaGaleria extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final int LARGURA_IMG = 140;
	private static final int ALTURA_IMG = 140;

	private TelaPrincipal principal;
	private Usuario usuarioLogado;

	private JPanel pnlCards;

	/**
	 * Create the panel.
	 */
	public TelaGaleria(TelaPrincipal principal, Usuario usuarioLogado) {
		this.principal = principal;
		this.usuarioLogado = usuarioLogado;

		setLayout(new MigLayout("wrap 1, fill, insets 15", "[grow, fill]", "[][grow, fill][]"));

		// Título
		JLabel lblTitulo = new JLabel("Galeria de Cervejas");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
		add(lblTitulo, "alignx center");

		// Área com os cards (4 por linha) dentro de um scroll
		pnlCards = new JPanel(new MigLayout("wrap 4, insets 5", "[grow, fill][grow, fill][grow, fill][grow, fill]"));
		JScrollPane scroll = new JScrollPane(pnlCards);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		add(scroll, "grow");

		// Botão Voltar
		JButton btnVoltar = new JButton("Voltar");
		btnVoltar.addActionListener(e -> this.principal.mostrar(new padrao()));
		add(btnVoltar, "alignx left");

		carregarCervejas();
	}

	private void carregarCervejas() {
		pnlCards.removeAll();

		try {
			List<Cerveja> cervejas = new CervejaDAO().listarTodas();

			int exibidas = 0;

			for (Cerveja c : cervejas) {
				ImageIcon icone = carregarImagem(c.getCaminho_imagem(), LARGURA_IMG, ALTURA_IMG);

				// cerveja sem imagem é ignorada
				if (icone == null) {
					continue;
				}

				pnlCards.add(criarCard(c, icone));
				exibidas++;
			}

			if (exibidas == 0) {
				pnlCards.add(new JLabel("Nenhuma cerveja com imagem cadastrada ainda."), "span 4");
			}
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar as cervejas:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
		}

		pnlCards.revalidate();
		pnlCards.repaint();
	}

	// Monta o "cartão" de uma cerveja: imagem em cima, nome embaixo
	private JPanel criarCard(Cerveja c, ImageIcon icone) {
		JPanel card = new JPanel(new MigLayout("wrap 1, insets 8", "[grow, center]"));
		card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
		card.setToolTipText(c.getEstilo() + " - " + c.getFabricante());

		JLabel lblImagem = new JLabel();
		lblImagem.setHorizontalAlignment(SwingConstants.CENTER);
		lblImagem.setIcon(icone);
		card.add(lblImagem, "w " + LARGURA_IMG + "!, h " + ALTURA_IMG + "!");

		JLabel lblNome = new JLabel(c.getNome(), SwingConstants.CENTER);
		lblNome.setFont(new Font("SansSerif", Font.BOLD, 12));
		card.add(lblNome, "growx");

		return card;
	}

	/**
	 * Lê a imagem do caminho salvo no banco e reduz para caber em largura x altura,
	 * mantendo a proporção. Retorna null se não conseguir carregar.
	 */
	private ImageIcon carregarImagem(String caminho, int largura, int altura) {
		if (caminho == null || caminho.trim().isEmpty()) {
			return null;
		}

		try {
			File arquivo = new File(caminho);
			if (!arquivo.exists()) {
				return null;
			}

			BufferedImage original = ImageIO.read(arquivo);
			if (original == null) {
				return null; // arquivo não é uma imagem válida
			}

			// calcula a escala para caber no espaço sem distorcer
			double escala = Math.min((double) largura / original.getWidth(), (double) altura / original.getHeight());
			int novaLargura = Math.max(1, (int) (original.getWidth() * escala));
			int novaAltura = Math.max(1, (int) (original.getHeight() * escala));

			Image redimensionada = original.getScaledInstance(novaLargura, novaAltura, Image.SCALE_SMOOTH);
			return new ImageIcon(redimensionada);
		} catch (IOException e) {
			return null;
		}
	}

}