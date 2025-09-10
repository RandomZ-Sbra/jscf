package utils.parser.ll1;

import java.io.File;
import java.io.PrintStream;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import utils.TableGenerator;
import utils.grammar.Grammar;
import utils.grammar.Grammars;
import utils.grammar.production.Production;
import utils.simpleStructures.Pair;

public class ParsingTable {
	private Grammar<String> grammar;
	private Map<String, Set<String>> first;
	private Map<String, Set<String>> follow;

	public ParsingTable(Grammar<String> g) {
		grammar = g;
		first = Grammars.first(grammar);
		follow = Grammars.follow(grammar, first);
	}

	public LL1Table generateParsingTable() {
		LL1Table table = new LL1Table(grammar.getNonTerminal().size());
		Production<String> p = grammar.getProduction();
		for (String left : grammar.getNonTerminal()) {
			table.put(left, new Hashtable<>());
			for (String firstSymbol : first.get(left)) { // Encontrar first a
				if (firstSymbol != Production.EMPTY) {
					Hashtable<List<String>, Integer> rules = p.getElem(p.indexOf(left));
					Iterator<Entry<List<String>, Integer>> it = rules.entrySet().iterator();
					while (it.hasNext()) {
						Entry<List<String>, Integer> entry = it.next();
						String currentFirst = null; // TODO: encontrar la regla que genera ese first...
						if (grammar.isTerminal(entry.getKey().get(0)))
							currentFirst = entry.getKey().get(0);
						else if (first.get(entry.getKey().get(0)).contains(firstSymbol))
							currentFirst = firstSymbol;
						if (entry.getKey().size() > 0 && firstSymbol.equals(currentFirst)) { // para cada first
																								// a hacer una
																								// entrada del
																								// tipo A -> a
							table.get(left).computeIfAbsent(firstSymbol, k -> new LinkedList<>()).add(
									new LL1Item(entry.getValue(), grammar.getProductionList().get(grammar.encuentraIndiceProd(left, entry.getKey()))));
						}
					}
				} else {
					for (String followSymbol : follow.get(left))
						table.get(left).computeIfAbsent(followSymbol, k -> new LinkedList<>())
								.add(new LL1Item(p.getElem(p.indexOf(left)).get(Production.LAMBDA_PROD),
										new Pair<String, List<String>>(left, Production.LAMBDA_PROD)));
				}
			}
		}
		return table;
	}

	public static <E> void printTable(Grammar<E> grammar, LL1Table table, PrintStream out) {
		List<List<String>> rows = new LinkedList<>();
		List<String> header = new LinkedList<>();
		header.add("");
		for (String nonTerm : grammar.getNonTerminal()) {
			List<String> row = new LinkedList<>();
			row.add(nonTerm);
			Map<String, List<LL1Item>> currentRow = table.get(nonTerm);
			StringBuilder sb = new StringBuilder();
			for (String terminal : grammar.getTerminal().keySet()) {
				if (!header.contains(terminal))
					header.add(terminal);
				if (currentRow.containsKey(terminal))
					currentRow.get(terminal).forEach(ll1item -> {sb.append(ll1item.getRule().getLeft()); sb.append(" -> "); ll1item.getRule().getRight().forEach(right -> {sb.append(right); sb.append(" ");});});
				row.add(sb.toString());
				sb.setLength(0);
			}
			rows.add(row);
		}
		TableGenerator tg = new TableGenerator();
		out.println(tg.generateTable(header, rows));
	}

	public static void main(String[] args) throws Exception {
		Grammar<String> g = Grammars.parseFile(new File("./lltest.txt"));

		ParsingTable pTable = new ParsingTable(g);
		ParsingTable.printTable(g, pTable.generateParsingTable(), System.out);
	}
}
