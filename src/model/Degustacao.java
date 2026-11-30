package model;

import java.time.LocalDate;

public class Degustacao {

    private int id;
    private Usuario usuario;
    private Cerveja cerveja;
    private LocalDate dataDegustacao;
    private String localDegustacao;
    private double nota;
    private String comentarios;

    // Construtor vazio
    public Degustacao() {
    }

    // Construtor sem ID
    public Degustacao(Usuario usuario, Cerveja cerveja, LocalDate dataDegustacao, 
                      String localDegustacao, double nota, String comentarios) {
        this.usuario = usuario;
        this.cerveja = cerveja;
        this.dataDegustacao = dataDegustacao;
        this.localDegustacao = localDegustacao;
        this.nota = nota;
        this.comentarios = comentarios;
    }

    // Construtor completo 
    public Degustacao(int id, Usuario usuario, Cerveja cerveja, LocalDate dataDegustacao, 
                      String localDegustacao, double nota, String comentarios) {
        this.id = id;
        this.usuario = usuario;
        this.cerveja = cerveja;
        this.dataDegustacao = dataDegustacao;
        this.localDegustacao = localDegustacao;
        this.nota = nota;
        this.comentarios = comentarios;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Cerveja getCerveja() {
        return cerveja;
    }

    public void setCerveja(Cerveja cerveja) {
        this.cerveja = cerveja;
    }

    public LocalDate getDataDegustacao() {
        return dataDegustacao;
    }

    public void setDataDegustacao(LocalDate dataDegustacao) {
        this.dataDegustacao = dataDegustacao;
    }

    public String getLocalDegustacao() {
        return localDegustacao;
    }

    public void setLocalDegustacao(String localDegustacao) {
        this.localDegustacao = localDegustacao;
    }

    public double getNota() {
        return nota;
    }

    public void setNota(double nota) {
        if (nota < 0 || nota > 10) {
            throw new IllegalArgumentException("A nota deve estar entre 0 e 10.");
        }
        this.nota = nota;
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }

    @Override
    public String toString() {
        String nomeCerveja = (cerveja != null) ? cerveja.getNome() : "Desconhecida";
        return nomeCerveja + " - Nota: " + nota + " (" + dataDegustacao + ")";
    }
}
