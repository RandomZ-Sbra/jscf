package utils.parser.slr;

import java.util.HashSet;

import utils.grammar.Grammar;

public class LR1Goto{
    private LR1Closure closure;

    public LR1Goto(Grammar<String> grammar){
        this.closure = new LR1Closure(grammar);
    }

    public HashSet<LR1Item> goTo(HashSet<LR1Item> items, String simbolo){
        HashSet<LR1Item> gotoSet = new HashSet<>();

        for(LR1Item item : items){
            if(simbolo.equals(item.getActual())){
                LR1Item newItem = new LR1Item(item.getIzquierda(), item.getDerecha(), item.getPuntero() + 1, item.getSiguiente());
                gotoSet.add(newItem);
            }
        }

        gotoSet = closure.cierre(gotoSet);
        //gotoSet.removeIf(item -> item.getDerecha().contains(Production.EMPTY));
        return gotoSet;
    }
}