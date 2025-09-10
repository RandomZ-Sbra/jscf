package utils.grammar.production;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map.Entry;


import utils.graph.HeapAutomaton;

public class Production<E> extends HeapAutomaton<Hashtable<List<String>, Integer>, String> {
    private HashMap<String, E> terminalProd;
	public static final String END = "$";
    public static final String EMPTY = "lambda";
    public static final List<String> LAMBDA_PROD = Collections.unmodifiableList(List.of(EMPTY));

    public Production() {
        super(true);
        terminalProd = new HashMap<>(50);
    }

    public void addProduction(String nonTerminal, int number, String... production) {
        if (this.indexOf(nonTerminal) == -1)
            throw new IllegalArgumentException(
                    "Non-terminal symbol is not present in the production alphabet.\n\tAdd the symbol by using addNonTerminal method first...");
        for (String prod : production) {
            if (this.indexOf(prod) != -1) { // El símbolo actual de la producción es un no-terminal.
                this.setFinal(this.indexOf(nonTerminal), false);
                this.addConnection(nonTerminal, prod, prod::equals);
            } else if (!terminalProd.containsKey(prod) && !prod.equals(EMPTY)) // El símbolo actual de la producción no está en ningún
                                                        // alfabeto.
                throw new IllegalArgumentException("The symbol '" + prod + "' in the production " + nonTerminal + " -> "
                        + Arrays.toString(production) + " is not present in any of the alphabets.");
        }
        List<String> term = Arrays.asList(production);
        if (term.contains(EMPTY) && term.size() > 1) {
            term.removeIf(EMPTY::equals);
        } else if (term.contains(EMPTY))
			term = LAMBDA_PROD; //FIXME changed
        this.getElem(this.indexOf(nonTerminal)).put(term, number);
    }

    public E addTerminal(String symbol, E elem) {
        if (elem == null && !symbol.equals(elem))
            System.err.println("WRN: Null elements must only be added to Lambda expression.\nINF: The symbol "
                    + symbol + " had been replaced for Lambda...");
        if (this.indexOf(symbol) != -1)
            throw new RuntimeException("Symbol '" + symbol + "' is present in non-terminal alphabet.");
        else if (symbol.equals(EMPTY) || elem == null)
            return terminalProd.put(EMPTY, null);
        else if (terminalProd.values().contains(elem))
            throw new RuntimeException("Redundant expression: Elem '" + elem.toString() + "' is already present in terminal production.");
        return terminalProd.put(symbol, elem);
    }

    public boolean addNonTerminal(String symbol) {
        if (terminalProd.keySet().contains(symbol))
            throw new RuntimeException("Redundant symbol: Symbol '" + symbol + "' is present in terminal alphabet.");
        if (symbol.equals(EMPTY)) {
            throw new RuntimeException("Lambda (empty) symbol '" + EMPTY + "' cannot be non-terminal.");
        }
        this.addLabeledState(symbol, new Hashtable<>(), true);
        return true;
    }

    @SafeVarargs
    public final List<String> translateElems(E... elems) {
        var res = new ArrayList<String>();
        if (!terminalProd.values().containsAll(Arrays.asList(elems)))
            throw new IllegalArgumentException("Some production elements are not present in the terminal alphabet productions.\nAll elements must be added to the alphabet first");
        HashMap<E, String> learner = new HashMap<>();
        if (terminalProd.containsValue(null))
            learner.put(null, EMPTY);
            for (int i = 0; i < elems.length; i++) {
                String s = learner.get(elems[i]);
                if (s != null) {
                    res.add(s);
                } else
                    for (Entry<String, E> e : terminalProd.entrySet()) {
                        learner.put(e.getValue(), e.getKey());
                        if (e.getValue() != null && e.getValue().equals(elems[i])) {
                            res.add(e.getKey());
                            break;
                        }
                    }
            }
        return res;
    }

    public List<E> translateChain(String... chain) {
        ArrayList<E> res = new ArrayList<>();
        for (int i = 0; i < chain.length; i++) {
            if (terminalProd.containsKey(chain[i]))
                res.add(terminalProd.get(chain[i]));
            else
                return null;
        }
        return res;
    }

    public boolean containsTerminal(String symbol) {
        return symbol.equals(EMPTY) || terminalProd.containsKey(symbol);
    }

    public HashMap<String, E> getTerminalProd() {
        return terminalProd;
    }
}
