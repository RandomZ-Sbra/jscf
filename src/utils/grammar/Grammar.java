package utils.grammar;

import java.util.HashSet;
import java.util.Hashtable;
import java.util.LinkedList;
import java.util.List;

import utils.exceptions.WrongSymbolException;
import utils.grammar.production.Production;
import utils.parser.slr.LR1Item;
import utils.simpleStructures.Pair;

/**
 * Clase para representar una gramática de múltiples formas en java. Usa una
 * lista para las producciones, pero también utiliza un objeto del tipo
 * {@link utils.grammar.production.Production producción} para representar un
 * {@link utils.graph.Automaton autómata} con las reglas de producción.
 * 
 * TODO documentación...
 */
public class Grammar<E> {
	private Hashtable<String, E> terminal;
	private HashSet<String> nonTerminal;
	private List<Pair<String, List<String>>> productions;
	private String axiome;
	private Production<E> prod;

	public Grammar(Hashtable<String, E> terminals, HashSet<String> nonTerminals,
			List<Pair<String, List<String>>> productions, String axiome) {
		if (terminals.contains(Production.END) || nonTerminals.contains(Production.END)
				|| nonTerminals.contains(Production.EMPTY))
			throw new WrongSymbolException();
		this.terminal = new Hashtable<>(terminals);
		this.nonTerminal = new HashSet<>(nonTerminals);
		this.productions = new LinkedList<>(productions);
		terminal.remove(Production.EMPTY);
		this.axiome = axiome;
		prod = new Production<>();
		terminals.keySet().forEach((str) -> {
			// if (str.equals(Production.EMPTY))
			// terminal.put(Production.EMPTY, terminals.get(str));
			prod.addTerminal(str, terminals.get(str));
		});
		nonTerminals.forEach(prod::addNonTerminal);
		int number = 0; // Estaba = 1??
		for (Pair<String, List<String>> pair : productions) {
			prod.addProduction(pair.getLeft(), number++, pair.getRight().toArray(new String[pair.getRight().size()]));
		}
		prod.setInitState(axiome);
	}

	@Override
	public String toString() {
		StringBuffer res = new StringBuffer("Terminales = { " + terminal.keySet().toString()
				.substring(1, terminal.keySet().toString().length() - 1).replace(",", "") + " }\n");
		res.append("NoTerminales = { "
				+ nonTerminal.toString().substring(1, nonTerminal.toString().length() - 1).replace(",", "") + " }\n");
		res.append("Axioma = " + axiome + "\n");
		res.append("Producciones = {\n");
		for (int i = 0; i < productions.size(); i++) {
			res.append(productions.get(i).getLeft() + " -> " + productions.get(i).getRight().toString()
					.substring(1, productions.get(i).getRight().toString().length() - 1).replace(",", "") + "\n");
		}
		res.append("\t}");
		return res.toString();
	}

	public String getAxiome() {
		return axiome;
	}

	public HashSet<String> getNonTerminal() {
		return nonTerminal;
	}

	public Hashtable<String, E> getTerminal() {
		return terminal;
	}

	public Production<E> getProduction() {
		return prod;
	}

	public List<Pair<String, List<String>>> getProductionList() {
		return productions;
	}

	public boolean isNonTerminal(String s) {
		return !s.equals(Production.EMPTY) && this.nonTerminal.contains(s);
	}

	public boolean isTerminal(String s) {
		return s.equals(Production.EMPTY) || this.terminal.containsKey(s);
	}

	public HashSet<Pair<String, List<String>>> getProdsIzq(String noTerminal) {
		// if (prod.containsTerminal(noTerminal) || !nonTerminal.contains(noTerminal))
		// throw new IllegalArgumentException("The argument for the called method MUST
		// be a non terminal symbol contained in the grammar.");
		// int prevState = prod.setCurrentState(prod.indexOf(noTerminal));
		HashSet<Pair<String, List<String>>> reglasAux = new HashSet<Pair<String, List<String>>>();
		for (Pair<String, List<String>> regla : this.productions) {
			if (regla.getLeft().equals(noTerminal)) {
				reglasAux.add(regla);
			}
		}
		return reglasAux;
	}

	public int encuentraIndiceProd(LR1Item regla) {
		if (prod.containsTerminal(regla.getIzquierda()) || !nonTerminal.contains(regla.getIzquierda()))
			throw new IllegalArgumentException(
					"The argument for the called method MUST be a non terminal symbol contained in the grammar.");
		int prevState = prod.setCurrentState(prod.indexOf(regla.getIzquierda()));
		List<String> right = regla.getDerecha().isEmpty() ? Production.LAMBDA_PROD : regla.getDerecha();
		Integer res = prod.getElement().get(right);
		prod.setCurrentState(prevState);
		if (res == null)
			return -1;
		// for(int i = 0; i < productions.size(); i++){
		// if(mismaRegla(productions.get(i), regla)){
		// return i;
		// }
		// }
		return res;
	}

	public int encuentraIndiceProd(String izquierda, List<String> derecha) {
		if (prod.containsTerminal(izquierda) || !nonTerminal.contains(izquierda))
			throw new IllegalArgumentException(
					"The argument for the called method MUST be a non terminal symbol contained in the grammar.");
		// int res = -1;
		// for (int i = 0; i < productions.size(); i++) {
		// Pair<String, List<String>> r = productions.get(i);
		// if (r.getLeft().equals(izquierda) && r.getRight().equals(derecha)) {
		// res = i;
		// break;
		// }
		// }
		Integer res = prod.getElem(prod.indexOf(izquierda)).get(derecha);
		return res == null ? -1 : res;
	}

	// private boolean mismaRegla (Pair<String, List<String>> regla, Object obj) {
	// if (regla == obj) return true;

	// if(obj == null) return false;

	// if(regla.getClass() != obj.getClass()) return false;

	// final Pair<String, List<String>> otro = (Pair<String, List<String>>) obj;

	// if(!Objects.equals(regla.getLeft(), otro.getLeft())) return false;

	// if(!Objects.equals(regla.getRight(), otro.getRight())) return false;

	// return true;
	// }
}
