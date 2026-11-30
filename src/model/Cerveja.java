package model;

public class Cerveja {
	
	private int id;
	private String nome;
	private String estilo;
	private double teor_alcoolico;
	private int ibu;
	private String pais_origem;
	private String fabricante;
	private String caminho_imagem;
	
	public Cerveja() {
		super();
	}

	public Cerveja(int id, String nome, String estilo, double teor_alcoolico, int ibu, String pais_origem,
			String fabricante, String caminho_imagem) {
		super();
		this.id = id;
		this.nome = nome;
		this.estilo = estilo;
		this.teor_alcoolico = teor_alcoolico;
		this.ibu = ibu;
		this.pais_origem = pais_origem;
		this.fabricante = fabricante;
		this.caminho_imagem = caminho_imagem;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getEstilo() {
		return estilo;
	}

	public void setEstilo(String estilo) {
		this.estilo = estilo;
	}

	public double getTeor_alcoolico() {
		return teor_alcoolico;
	}

	public void setTeor_alcoolico(double teor_alcoolico) {
		this.teor_alcoolico = teor_alcoolico;
	}

	public double getIbu() {
		return ibu;
	}

	public void setIbu(int ibu) {
		this.ibu = ibu;
	}

	public String getPais_origem() {
		return pais_origem;
	}

	public void setPais_origem(String pais_origem) {
		this.pais_origem = pais_origem;
	}

	public String getFabricante() {
		return fabricante;
	}

	public void setFabricante(String fabricante) {
		this.fabricante = fabricante;
	}

	public String getCaminho_imagem() {
		return caminho_imagem;
	}

	public void setCaminho_imagem(String caminho_imagem) {
		this.caminho_imagem = caminho_imagem;
	}

	

}
