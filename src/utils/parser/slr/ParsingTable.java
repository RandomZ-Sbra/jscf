package utils.parser.slr;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import utils.TableGenerator;
import utils.grammar.Grammar;
import utils.grammar.Grammars;
import utils.grammar.production.Production;

public class ParsingTable {
	private Grammar<String> grammar;
	private CanonicalCollection canonicalCollection;
	Map<String, Set<String>> first;
	Map<String, Set<String>> follow;

	public ParsingTable(Grammar<String> grammar) {
		this.grammar = grammar;
		first = Grammars.first(grammar);
		//System.err.println(first);
		follow = Grammars.follow(Grammars.closuredGrammar(grammar), first);
		//System.err.println(follow);
		this.canonicalCollection = new CanonicalCollection(this.grammar);
	}

	public void generateParsingTable(Map<Integer, Map<String, Integer>> gotoTable,
			Map<Integer, Map<String, String>> actionTable) {
		List<HashSet<LR1Item>> canonicalCollectionList = this.canonicalCollection.buildCanonicalCollection();
		String prev;
		for (int i = 0; i < canonicalCollectionList.size(); i++) {
			HashSet<LR1Item> state = canonicalCollectionList.get(i);
			actionTable.put(i, new HashMap<>());
			gotoTable.put(i, new HashMap<>());

			for (LR1Item item : state) {
				if (item.getPuntero() == item.getDerecha().size()) {
					// Reducción
					if (item.getIzquierda().equals(grammar.getAxiome() + "'")) {
						// Item inicial, se acepta
						if ((prev = actionTable.get(i).put("$", "accept")) != null && !prev.equals("accept")) 
							throw new RuntimeException("Error al generar la tabla de parse, la grámatica dada no acepta slr.\n\tConflicto en la regla " + i + " para el símbolo \"$\".");
					} else {
						// Calcular producción reducida y lookaheads
						int productionIndex = grammar.encuentraIndiceProd(item) + 1;
						Set<String> lookaheads = follow.get(item.getIzquierda()); // FIXME

						// Agregar reducciones a la tabla de acción
						for (String lookahead : lookaheads) {
							if (!lookahead.equals(Production.EMPTY)) {
								if ((prev = actionTable.get(i).put(lookahead, "reduce " + productionIndex)) != null && !prev.equals("reduce " + productionIndex))
								throw new RuntimeException("Error al generar la tabla de parse, la grámatica dada no acepta slr.\n\tConflicto en la regla " + productionIndex + " para el símbolo \"" + lookahead + "\" con \"" + prev + "\".");
							}
						}
					}
				} else {
					// Desplazamiento
					String symbol = item.getActual();
					HashSet<LR1Item> nextState = canonicalCollection.gotoFunction.goTo(state, symbol);

					if (grammar.isTerminal(symbol)) {
						int nextStateIndex = getIndex(canonicalCollectionList, nextState);
						if ((prev = actionTable.get(i).put(symbol, "shift " + nextStateIndex)) != null && !prev.equals("shift " + nextStateIndex))
							throw new RuntimeException("Error al generar la tabla de parse, la grámatica dada no acepta slr.\n\tConflicto en el estado " + i + " con la regla " + prev + " para el símbolo \"" + symbol + "\".");
					} else if (grammar.isNonTerminal(symbol)) {
						int nextStateIndex = getIndex(canonicalCollectionList, nextState);
						gotoTable.get(i).put(symbol, nextStateIndex);
					}
				}
			}

			// for(String terminal: grammar.getTerminal().keySet()){
			// if(!actionTable.get(i).containsKey(terminal)){
			// for(LR1Item item : state){
			// if(item.getPuntero() == item.getDerecha().size() &&
			// !item.getIzquierda().equals("S'")){
			// int productionIndex = grammar.encuentraIndiceProd(item);
			// actionTable.get(i).put(terminal, "reduce "+productionIndex);
			// }
			// }
			// }
			// }
		}
		//System.err.println(grammar);
	}

	private static int getIndex(List<HashSet<LR1Item>> colCanonList, HashSet<LR1Item> item) {
		for (int i = 0; i < colCanonList.size(); i++) {
			if (LR1Item.statesEqualLR0(colCanonList.get(i), item)) {
				return i;
			}
		}
		return -1;
	}

	public static <E> void printTables(Grammar<E> grammar, Map<Integer, Map<String, Integer>> gotoTable,
	Map<Integer, Map<String, String>> actionTable, PrintStream out) {
		TableGenerator tg = new TableGenerator();
		List<String> actionHeaders = new ArrayList<>();
		actionHeaders.add("state");
		// for (String s : a.grammar.getNonTerminal())
		// 	actionHeaders.add(s);
		List<List<String>> actionRows = new ArrayList<>();
		for (Integer i : actionTable.keySet()) {
			List<String> row = new ArrayList<>();
			row.add("" + i);
			for (String s : grammar.getTerminal().keySet()) {
				if (!actionHeaders.contains(s))
					actionHeaders.add(s);         
				if (actionTable.get(i).containsKey(s))
					row.add(actionTable.get(i).get(s));
				else
					row.add("");
			}
			if (actionTable.get(i).containsKey(Production.END))
				row.add(actionTable.get(i).get(Production.END));
			else
				row.add("");
			actionRows.add(row);
		}
		actionHeaders.add(Production.END);
		List<String> gotoHeaders = new ArrayList<>();
		gotoHeaders.add("state");
		// for (String s : a.grammar.getNonTerminal())
		// 	gotoHeaders.add(s);
		List<List<String>> gotoRows = new ArrayList<>();
		for (Integer i : gotoTable.keySet()) {
			List<String> row = new ArrayList<>();
			row.add("" + i);
			for (String s : grammar.getNonTerminal()) {
				if (!gotoHeaders.contains(s))
					gotoHeaders.add(s);
				if (gotoTable.get(i).containsKey(s)) {
					row.add(gotoTable.get(i).get(s).toString());
				} else {
					row.add("");
				}
			}
			gotoRows.add(row);
		}
		out.println("============ ACTION ============");
		out.println(tg.generateTable(actionHeaders, actionRows));
		out.println("============= GOTO =============");
		out.println(tg.generateTable(gotoHeaders, gotoRows));
	}
}