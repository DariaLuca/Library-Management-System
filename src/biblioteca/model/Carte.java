package biblioteca.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;
public class Carte implements Serializable {
    private static final long serialVersionUID = 1L;

    private String titlu;
    private String autor;
    private int anPublicatie;
    private String colectie;
    private String isbn;
    private boolean esteImprumutata;
    private Date dataImprumut;

    // Constructor, Getters, Setters, toString, equals/Hashcode (necesare pentru coletii)

    public Carte(String titlu, String autor, int anPublicatie, String colectie, String isbn) {
        this.titlu = titlu;
        this.autor = autor;
        this.anPublicatie = anPublicatie;
        this.colectie = colectie;
        this.isbn = isbn;
        this.esteImprumutata = false;
        this.dataImprumut = null;
    }

    // Constructor fara argumente (necesar uneori pentru deserializare)
    public Carte() {}

    // Getters
    public String getTitlu() {return titlu; }
    public String getAutor() {return autor; }
    public int getAnPublicatie() {return anPublicatie; }
    public String getColectie() {return colectie; }
    public String getIsbn() {return isbn; }
    public boolean isEsteImprumutata() {return esteImprumutata;}
    public Date getDataImprumut() {return dataImprumut;}

    //Setter
    public void setEsteImprumutata(boolean esteImprumutata) { this.esteImprumutata = esteImprumutata; }
    public void setDataImprumut(Date dataImprumt) { this.dataImprumut = dataImprumt; }

    // Metoda pentru imprumut (actualizeaza starea)
    public void imprumuta(){
        if (!this.esteImprumutata) {
            this.esteImprumutata = true;
            this.dataImprumut = new Date();
        }
    }

    // Metoda pentru returnare
    public void returneza() {
        this.esteImprumutata = false;
        this.dataImprumut = null;
    }

    @Override
    public String toString() {
        return "ISBN: " + isbn + " | Titlu: " + titlu +  " | Autor: " + autor + " | An: " + anPublicatie + "  | Colectie: " + colectie + " | Stare: " +(esteImprumutata ? "Imprumutata (din " + dataImprumut + ")" : "Disponibila");
    }

    // Folosim ISBN ca baza pentru unicitate
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Carte carte = (Carte) o;
        return Objects.equals(isbn, carte.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }
}
