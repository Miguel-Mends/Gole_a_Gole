package telas;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;

public class TelaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaPrincipal frame = new TelaPrincipal();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public TelaPrincipal() {
	
        setTitle("Gole a Gole");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ===== Menu =====
        JMenuBar menuBar = new JMenuBar();

        JMenu menuCadastros = new JMenu("Degustação");
        JMenuItem itemCadastrar = new JMenuItem("Avaliar nova degustação");
        JMenuItem itemExclusao = new JMenuItem("Excluir avaliação");
        JMenuItem itemSair = new JMenuItem("Sair");
        menuCadastros.add(itemCadastrar);
        menuCadastros.add(itemExclusao);
        
        JMenuItem mntmNewMenuItem = new JMenuItem("Detalhes da degustação");
        menuCadastros.add(mntmNewMenuItem);
        menuCadastros.addSeparator();
        menuCadastros.add(itemSair);

        JMenu menuConsultar = new JMenu("Cervejas");
        JMenuItem itemConsultarVeiculos = new JMenuItem("Galeria de Cervejas");
        menuConsultar.add(itemConsultarVeiculos);

        
        
     

        menuBar.add(menuCadastros);
        menuBar.add(menuConsultar);
        
        JMenuItem mntmNewMenuItem_1 = new JMenuItem("Estatisticas");
        menuConsultar.add(mntmNewMenuItem_1);
        setJMenuBar(menuBar);
        
        JMenu mnhistorico= new JMenu("Historico");
        menuBar.add(mnhistorico);
        
        JMenuItem itemhistdegustacao = new JMenuItem("Historico de degustação");
        mnhistorico.add(itemhistdegustacao);

        // ===== Ações =====
        itemhistdegustacao.addActionListener(e -> mostrar(new TelaHistorico()));
        itemCadastrar.addActionListener(e -> mostrar(new TelaCadastroDegustacao()));

        // TODO: quando TelaConsulta e TelaVenda virarem JPanel:
        
        // itemRealizarVenda.addActionListener(e -> mostrar(new TelaVenda()));
       // itemRealizarVenda.addActionListener(e -> avisar());
        //itemExclusao.addActionListener(e -> mostrar(new TelaExclusao()));

       // itemSair.addActionListener(e -> System.exit(0));

        mostrar(new padrao());

	}
	
    public void mostrar(JPanel painel) {
        setContentPane(painel);
        revalidate();
        repaint();
    }

}
