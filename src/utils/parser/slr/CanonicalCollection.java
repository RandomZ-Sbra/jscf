package utils.parser.slr;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import utils.grammar.Grammar;
import utils.grammar.production.Production;
import utils.simpleStructures.Pair;

public class CanonicalCollection {
    private Grammar<String> grammar;
    private LR1Closure closure;
    protected LR1Goto gotoFunction;

    public CanonicalCollection(Grammar<String> grammar){
        this.grammar = grammar;
        this.closure = new LR1Closure(grammar);
        this.gotoFunction = new LR1Goto(grammar);
    }

    public List<HashSet<LR1Item>> buildCanonicalCollection(){
    List<HashSet<LR1Item>> canonicalCollection = new ArrayList<>();
    HashSet<LR1Item> estadoInicial = new HashSet<>();

    // Item inicial
    HashSet<String> inicial = new HashSet<>();
    inicial.add("$");
    List<String> derechaInicial = new ArrayList<>();
    derechaInicial.add(grammar.getAxiome());
    estadoInicial.add(new LR1Item(grammar.getAxiome() + "'", derechaInicial, 0, inicial));

    // Calcular cierre del estado inicial
    estadoInicial = closure.cierre(estadoInicial);
    canonicalCollection.add(estadoInicial);

    boolean cambiado;
    List<String> terminalesEnOrden = grammar.getTerminal().keySet().stream().collect(Collectors.toList());
    Collections.sort(terminalesEnOrden);
    do {
        var aux = new LinkedList<>(canonicalCollection);
        cambiado = false;

        for (HashSet<LR1Item> estado: aux) {
            for (Pair<String, List<String>> rule : grammar.getProductionList()) {
                String simbolo = rule.getLeft();
                HashSet<LR1Item> estadoGoTo = gotoFunction.goTo(estado, simbolo);
                if (!estadoGoTo.isEmpty() && !containsState(canonicalCollection, estadoGoTo)) {
                    canonicalCollection.add(estadoGoTo);
                    cambiado = true;
                }
            }

            for (String simbolo: terminalesEnOrden) {
                if (!simbolo.equals(Production.EMPTY)) {
                    HashSet<LR1Item> estadoGoTo = gotoFunction.goTo(estado, simbolo);
                    if (!estadoGoTo.isEmpty() && !containsState(canonicalCollection, estadoGoTo)) {
                        canonicalCollection.add(estadoGoTo);
                        cambiado = true;
                    }
                }
            }
        }
    } while (cambiado);
    
    // int state = 0;
    // for (HashSet<LR1Item> it : canonicalCollection) {
    //     System.out.println("======" + state++ + "======");
    //     it.forEach(lrit -> System.out.println(lrit));
    // }
    return canonicalCollection;
}


    private boolean containsState(Collection<HashSet<LR1Item>> coleccion, HashSet<LR1Item> estado){
        for(HashSet<LR1Item> estadosExistente: coleccion){
            if(LR1Item.statesEqualLR0(estadosExistente, estado)){
                return true;
            }
        }
        return false;
    }

    
}