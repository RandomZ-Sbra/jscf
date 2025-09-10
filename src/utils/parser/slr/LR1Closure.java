package utils.parser.slr;

import java.util.HashSet;
import java.util.List;

import utils.grammar.Grammar;
import utils.grammar.Grammars;
import utils.grammar.production.Production;
import utils.simpleStructures.Pair;
import java.util.*;

public class LR1Closure {
    private Grammar<String> grammar;
    Map<String, Set<String>> first;
    Map<String, Set<String>> follow;

    public LR1Closure(Grammar<String> grammar) {
        this.grammar = grammar;
        first = Grammars.first(grammar);
    }

    public HashSet<LR1Item> cierre(HashSet<LR1Item> items) {
        HashSet<LR1Item> closureSet = new HashSet<>(items);
        
        boolean changed;

        do {
            changed = false;
            HashSet<LR1Item> newItems = new HashSet<>();

            for (LR1Item item : closureSet) {
                String nextSymbol = item.getNextSymbol();
                if (nextSymbol != null && grammar.isNonTerminal(nextSymbol)) {
                    for (Pair<String, List<String>> production : grammar.getProdsIzq(nextSymbol)) {
                        HashSet<String> lookaheads = first.containsKey(item.getIzquierda())? new HashSet<>(first.get(item.getIzquierda())) : new HashSet<>(Set.of("$"));
                        //lookaheads.remove(Production.EMPTY);
                        LR1Item newItem = new LR1Item(production.getLeft(), production.getRight(), 0, lookaheads);
                        if (!containsState(closureSet, newItem) && !containsState(newItems, newItem)) {
                            newItems.add(newItem);
                            changed = true;
                        }
                    }
                }
            }
            closureSet.addAll(newItems);
        } while (changed);

        return closureSet;
    }

    private boolean containsState(HashSet<LR1Item> coleccion, LR1Item item) {
        for (LR1Item itemExistente : coleccion) {
            if (itemExistente.equalLR0(item)) {
                return true;
            }
        }
        return false;
    }

    // private HashSet<String> calculateLookaheads(LR1Item item, List<String> productionRight) {
    //     HashSet<String> lookaheads = new HashSet<>();

    //     List<String> beta = new ArrayList<>(productionRight.subList(item.getPuntero() +1 , productionRight.size()));
    //     beta.addAll(item.getSiguiente());

    //     lookaheads.addAll(getFirstSet(beta));

    //     return lookaheads;
    // }

    private HashSet<String> getFirstSet(List<String> symbols) {
        HashSet<String> firstSet = new HashSet<>();
        if (symbols.isEmpty()) {
            firstSet.add("$");
            return firstSet;
        }

        for (String symbol : symbols) {
            HashSet<String> symbolFirstSet = getFirstSet(symbol);
            firstSet.addAll(symbolFirstSet);

            if (!symbolFirstSet.contains(Production.EMPTY)) {
                break;
            }
        }

        return firstSet;
    }

    private HashSet<String> getFirstSet(String symbol) {
        HashSet<String> firstSet = new HashSet<>();

        if (grammar.isTerminal(symbol)) {
            firstSet.add(symbol);
        } else {
            for (Pair<String, List<String>> production : grammar.getProdsIzq(symbol)) {
                if (production.getRight().isEmpty()) {
                    firstSet.add(Production.EMPTY);
                } else {
                    firstSet.addAll(getFirstSet(production.getRight()));
                }
            }
        }

        return firstSet;
    }
}
