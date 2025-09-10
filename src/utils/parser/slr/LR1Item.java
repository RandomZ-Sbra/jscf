package utils.parser.slr;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import utils.grammar.production.Production;

public class LR1Item {

    private HashSet<String> siguiente;
    private String izquierda;
    private List<String> derecha;
    private int puntero;

    public LR1Item(String izquierda, List<String> derecha, int puntero, HashSet<String> siguiente) {
        if (derecha.size() == 1 && derecha.get(0).equals(Production.EMPTY)) {
            this.izquierda = izquierda;
            this.derecha = new ArrayList<>();
            this.puntero = 0;
            this.siguiente = siguiente;
        } else {
            this.izquierda = izquierda;
            this.derecha = derecha;
            this.puntero = puntero;
            this.siguiente = siguiente;
        }
    }

    public String getActual() {
        if (this.puntero == this.derecha.size()) {
            return null;
        }
        return this.derecha.get(puntero);
    }

    boolean goTo() {
        if (this.puntero >= this.derecha.size()) {
            return false;
        }
        puntero++;
        return true;
    }

    public String getNextSymbol() {
        if (this.puntero == this.derecha.size()) {
            return null;
        }
        return this.derecha.get(puntero);
    }

    public int getPuntero() {
        return this.puntero;
    }

    public List<String> getDerecha() {
        return this.derecha;
    }

    public HashSet<String> getSiguiente() {
        return this.siguiente;
    }

    public String getIzquierda() {
        return this.izquierda;
    }

    public void setSiguiente(HashSet<String> siguiente) {
        this.siguiente = siguiente;
    }

    public void setDerecha(List<String> derecha) {
        this.derecha = derecha;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (obj == null)
            return false;

        if (this.getClass() != obj.getClass())
            return false;

        final LR1Item otro = (LR1Item) obj;

        if (!Objects.equals(this.getIzquierda(), otro.getIzquierda()))
            return false;

        if (!Objects.equals(this.getDerecha(), otro.getDerecha()))
            return false;

        if (this.getPuntero() != otro.getPuntero())
            return false;

        // if(!Objects.equals(this.getSiguiente(), otro.getSiguiente())) return false;

        return true;
    }

    @Override
    public int hashCode() {
        return Objects.hash(izquierda, derecha, puntero, siguiente);
    }

    public boolean equalLR0(LR1Item item) {
        return this.izquierda.equals(item.getIzquierda()) && this.derecha.equals(item.getDerecha())
                && this.puntero == item.getPuntero();
    }

    public String toString() {
        String result = this.izquierda + " -> ";
        for (int i = 0; i < this.derecha.size(); i++) {
            if (i == puntero) {
                result += ".";
            }
            result += this.derecha.get(i);
            if (i != this.derecha.size() - 1) {
                result += " ";
            }
        }
        if (this.derecha.size() == this.puntero) {
            result += ".";
        }
        result += " , " + siguiente;
        return result;
    }

    public static boolean statesEqualLR0(HashSet<LR1Item> estado1, HashSet<LR1Item> estado2) {
        if (estado1.size() != estado2.size()) {
            return false;
        }

        for (LR1Item item1 : estado1) {
            boolean found = false;
            for (LR1Item item2 : estado2) {
                if (item1.equalLR0(item2)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }
}
