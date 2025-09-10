package utils.grammar;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.instrument.IllegalClassFormatException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Stack;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import utils.grammar.production.Production;
import utils.simpleStructures.Pair;

public final class Grammars {

	// private static <E> String[][] generateTableA(Grammar<E> g) { //FIXME...
	// 	Map<String, Set<String>> firstSet = first(g);
	// 	Map<String, Set<String>> followSet = follow(g, firstSet);
	// 	var productions = g.getProductionList();

	// 	Set<String> terminals = new HashSet<>();
	// 	Set<String> nonTerminals = new HashSet<>();

	// 	// Identifica los terminales y no terminales
	// 	for (Pair<String, List<String>> production : productions) {
	// 		nonTerminals.add(production.getLeft());
	// 		for (String symbol : production.getRight()) {
	// 			if (!nonTerminals.contains(symbol) && !symbol.equals(Production.EMPTY)) {
	// 				terminals.add(symbol);
	// 			}
	// 		}
	// 	}
	// 	terminals.add("$"); // Agrega el símbolo de fin de cadena

	// 	// Construye la tabla de análisis
	// 	String[][] parserTable = new String[productions.size() + 1][terminals.size() + nonTerminals.size() + 1];

	// 	// Inicializa la tabla con "Err"
	// 	for (int i = 0; i < parserTable.length; i++) {
	// 		for (int j = 0; j < parserTable[0].length; j++) {
	// 			parserTable[i][j] = "Err";
	// 		}
	// 	}

	// 	List<String> term = Arrays.asList(terminals.toArray(new String[terminals.size()]));

	// 	// Llena la tabla con las acciones correspondientes
	// 	for (int i = 0; i < productions.size(); i++) {
	// 		Pair<String, List<String>> production = productions.get(i);
	// 		String nonTerminal = production.getLeft();

	// 		for (String symbol : firstSet.get(nonTerminal)) {
	// 			if (!symbol.equals(Production.EMPTY)) {
	// 				parserTable[i][terminals.size() + nonTerminals.size()] = nonTerminal;
	// 				parserTable[i][term.indexOf(symbol)] = "Sh" + i;
	// 			} else {
	// 				for (String followSymbol : followSet.get(nonTerminal)) {
	// 					parserTable[i][term.indexOf(followSymbol)] = "Rd" + i;
	// 				}
	// 				if (followSet.get(nonTerminal).contains("$")) {
	// 					parserTable[i][terminals.size()] = "Acc";
	// 				}
	// 			}
	// 		}
	// 	}

	// 	return parserTable;
	// }

	// private static <E> Map<String, Map<String, String>> generateTable(Grammar<E> g) { //FIXME...
	// 	Map<String, Map<String, String>> table = new HashMap<>();
	// 	List<Pair<String, List<String>>> productions = g.getProductionList();
	// 	Map<String, Set<String>> first = first(g);
	// 	Map<String, Set<String>> follow = follow(g, first);

	// 	for (Pair<String, List<String>> productionEntry : productions) {
	// 		String nonTerminal = productionEntry.getLeft();
	// 		List<String> productionRules = productionEntry.getRight();

	// 		for (String rule : productionRules) {
	// 			Set<String> firstSet = first.get(rule);

	// 			for (String terminal : firstSet) {
	// 				if (!table.containsKey(nonTerminal)) {
	// 					table.put(nonTerminal, new HashMap<>());
	// 				}

	// 				if (table.get(nonTerminal).containsKey(terminal)) {
	// 					throw new IllegalArgumentException(
	// 							"Conflicting rules for (" + nonTerminal + ", " + terminal + ")");
	// 				}

	// 				table.get(nonTerminal).put(terminal, rule);
	// 			}

	// 			if (firstSet.contains("epsilon")) {
	// 				Set<String> followSet = follow.get(nonTerminal);

	// 				for (String terminal : followSet) {
	// 					if (!table.containsKey(nonTerminal)) {
	// 						table.put(nonTerminal, new HashMap<>());
	// 					}

	// 					if (table.get(nonTerminal).containsKey(terminal)) {
	// 						throw new IllegalArgumentException(
	// 								"Conflicting rules for (" + nonTerminal + ", " + terminal + ")");
	// 					}

	// 					table.get(nonTerminal).put(terminal, rule);
	// 				}
	// 			}
	// 		}
	// 	}

	// 	return table;
	// }

	/**
	 * Saca el set de primeros de una gramática dada.
	 * 
	 * @param <E>       Cualquier objeto de java para asociar con los no
	 *                  terminales.
	 * @param g {@link utils.grammar.Grammar gramática} de la cuál se saca el set de
	 *          primeros.
	 */
	public static <E> Map<String, Set<String>> first(Grammar<E> g) {
		Map<String, Set<String>> firstSet = new HashMap<>();
		Stack<String> visited = new Stack<>();
		Production<E> p = g.getProduction();
		String currentNode = g.getAxiome();
		var it = g.getNonTerminal().iterator();
		boolean next = true;
		while (next) {
			p.setCurrentState(p.indexOf(currentNode));
			firstHelper(p, currentNode, firstSet, visited);
			if (next = it.hasNext()) {
				currentNode = it.next();
			}
		}
		p.reset();
		return firstSet;
	}

	/**
	 * No me juzguen, quedaban 3h para la entrega...
	 */
	private static <E> Set<String> firstHelper(Production<E> p, String currentNode, Map<String, Set<String>> firstSet,
			Stack<String> visited) {
		if (visited.contains(currentNode)) {
			// Avoid infinite recursion for cyclic grammars
			return firstSet.get(currentNode);
		}

		visited.push(currentNode);
		List<List<String>> productions = p.getElement().keySet().stream().collect(Collectors.toList());
		Comparator<List<String>> cmp = (l0, l1) -> {
			if (l0.get(0).equals(currentNode) && !l1.get(0).equals(currentNode))
				return 1;
			else if (!l0.get(0).equals(currentNode) && l1.get(0).equals(currentNode))
				return -1;
			return 0;
		};
		Collections.sort(productions, cmp);
		// Iterate over productions of the current non-terminal
		for (List<String> prod : productions) {
			Set<String> prodSet = new HashSet<>();
			for (int i = 0; i < prod.size(); i++) {
				String symbol = prod.get(i);

				if (p.containsTerminal(symbol)) {
					// if (symbol.equals(Production.EMPTY) && prod.size() == 1 ||
					// !symbol.equals(Production.EMPTY)) {
					// Terminal found, add to first set and stop
					// if (prodSet.contains(Production.EMPTY))
					// prodSet.remove(Production.EMPTY);
					prodSet.add(symbol);
					if (symbol.equals(Production.EMPTY))
						continue;
					break;
					// }
				} else {
					// Non-terminal found, recursively explore its productions
					Set<String> firstOfNext = null;
					int aux = p.currentState();
					if (p.tryNavigate(p.indexOf(symbol), symbol))
						firstOfNext = firstHelper(p, symbol, firstSet, visited);
					p.setCurrentState(aux);
					// Add first set of the non-terminal to the current non-terminal's first set
					if (firstOfNext != null) {
						prodSet.addAll(firstOfNext);
						// firstSet.computeIfAbsent(currentNode, k -> new
						// HashSet<>()).addAll(firstOfNext);
						// Check if epsilon is in the first set of the non-terminal
						// if (prodSet.contains(Production.EMPTY) &&
						// !firstOfNext.contains(Production.EMPTY))
						// prodSet.remove(Production.EMPTY);
						if (firstOfNext.contains(Production.EMPTY))
							continue;
						break;
					} else if (symbol.equals(currentNode)) {
						if (p.getElement().keySet().contains(Arrays.asList(Production.EMPTY)))
							continue;
						break;
					}
				}
			}
			firstSet.computeIfAbsent(currentNode, k -> new HashSet<>()).addAll(prodSet);
		}
		return firstSet.get(currentNode);
	}

	public static <E> Grammar<E> closuredGrammar(Grammar<E> g) {
		String newAxiome = g.getAxiome() + "'";
		g.getNonTerminal().add(newAxiome);
		ArrayList<String> closureProd = new ArrayList<>();
		closureProd.add(g.getAxiome());
		g.getProductionList().add(new Pair<String, List<String>>(newAxiome, closureProd));
		Grammar<E> res = new Grammar<>(g.getTerminal(), g.getNonTerminal(), g.getProductionList(), newAxiome);
		g.getNonTerminal().remove(newAxiome);
		g.getProductionList().removeLast();
		return res;
	}

	public static <E> void getClosure(Grammar<E> g) {
		String newAxiome = g.getAxiome() + "'";
		g.getNonTerminal().add(newAxiome);
		try {
			Field f = g.getClass().getDeclaredField("axiome");
			f.setAccessible(true);
			f.set(g, newAxiome);
		} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
			
			e.printStackTrace();
		}
		ArrayList<String> closureProd = new ArrayList<>();
		closureProd.add(g.getAxiome());
		g.getProductionList().addFirst(new Pair<String, List<String>>(newAxiome, closureProd));
		Production<E> prod = g.getProduction();
		prod.addNonTerminal(newAxiome);
		prod.setInitState(newAxiome);
		prod.addProduction(newAxiome, 0, closureProd.toArray(new String[1]));
	}

	// FIXME: intentar optimizar esta BURRADA computacional...
	public static <E> Map<String, Set<String>> follow(Grammar<E> g, Map<String, Set<String>> firstSet) {
		if (firstSet == null)
			firstSet = first(g);
		Map<String, Set<String>> followSet = new HashMap<>();
		HashMap<String, HashSet<String>> toFollow = new HashMap<>(); // A izquierda añado follow(derecha)
		Set<String> initialFollow = new HashSet<>();
		Production<E> p = g.getProduction();
		initialFollow.add(Production.END);
		var it = g.getNonTerminal().iterator();
		followSet.put(g.getAxiome(), initialFollow);
		while (it.hasNext()) {
			String currentNode = it.next();
			followSet.computeIfAbsent(currentNode, k -> new HashSet<>());
			p.setCurrentState(p.indexOf(currentNode));
			for (List<String> prod : p.getElement().keySet()) {
				for (int i = 0; i < prod.size(); i++) {
					String current = prod.get(i);
					if (!p.containsTerminal(current)) {
						if (i < prod.size() - 1) {
							int j = i;
							String rightSymbol = prod.get(++j);
							boolean endFollow = false;
							while (!endFollow) {
								if (p.containsTerminal(rightSymbol)) {
									endFollow = true;
									followSet.computeIfAbsent(current, k -> new HashSet<>()).add(rightSymbol);
								} else {
									followSet.computeIfAbsent(current, k -> new HashSet<>())
											.addAll(firstSet.get(rightSymbol));
									if (followSet.get(current).contains(Production.EMPTY)) {
										// followSet.get(current).remove(Production.EMPTY);
										if (!current.equals(currentNode))
											toFollow.computeIfAbsent(current, k -> new HashSet<>()).add(currentNode);
										if (j < prod.size() - 1)
											rightSymbol = prod.get(++j);
										else
											endFollow = true;
									} else
										endFollow = true;
								}
							}
						} else if (!current.equals(currentNode)) {
							toFollow.computeIfAbsent(current, k -> new HashSet<>()).add(currentNode);
						}
					}
				}
			}
		}
		Stack<String> updated = new Stack<>();
		for (Map.Entry<String, HashSet<String>> entry : toFollow.entrySet()) {
			followHelper(entry.getKey(), followSet, toFollow, updated);
		}
		p.reset();
		return followSet;
	}

	public static <E> Map<String, Set<String>> follow(Grammar<E> g) {
		Map<String, Set<String>> firstSet = first(g);
		Map<String, Set<String>> followSet = new HashMap<>();
		HashMap<String, HashSet<String>> toFollow = new HashMap<>(); // A izquierda añado follow(derecha)
		Set<String> initialFollow = new HashSet<>();
		Production<E> p = g.getProduction();
		initialFollow.add(Production.END);
		var it = g.getNonTerminal().iterator();
		followSet.put(g.getAxiome(), initialFollow);
		while (it.hasNext()) {
			String currentNode = it.next();
			followSet.computeIfAbsent(currentNode, k -> new HashSet<>());
			p.setCurrentState(p.indexOf(currentNode));
			for (List<String> prod : p.getElement().keySet()) {
				for (int i = 0; i < prod.size(); i++) {
					String current = prod.get(i);
					if (!p.containsTerminal(current)) {
						if (i < prod.size() - 1) {
							int j = i;
							String rightSymbol = prod.get(++j);
							boolean endFollow = false;
							while (!endFollow) {
								if (p.containsTerminal(rightSymbol)) {
									endFollow = true;
									followSet.computeIfAbsent(current, k -> new HashSet<>()).add(rightSymbol);
								} else {
									followSet.computeIfAbsent(current, k -> new HashSet<>())
											.addAll(firstSet.get(rightSymbol));
									if (followSet.get(current).contains(Production.EMPTY)) {
										// followSet.get(current).remove(Production.EMPTY);
										if (!current.equals(currentNode))
											toFollow.computeIfAbsent(current, k -> new HashSet<>()).add(currentNode);
										if (j < prod.size() - 1)
											rightSymbol = prod.get(++j);
										else
											endFollow = true;
									} else
										endFollow = true;
								}
							}
						} else if (!current.equals(currentNode)) {
							toFollow.computeIfAbsent(current, k -> new HashSet<>()).add(currentNode);
						}
					}
				}
			}
		}
		Stack<String> updated = new Stack<>();
		for (Map.Entry<String, HashSet<String>> entry : toFollow.entrySet()) {
			followHelper(entry.getKey(), followSet, toFollow, updated);
		}
		p.reset();
		return followSet;
	}

	private static <E> Set<String> followHelper(String currentNode, Map<String, Set<String>> followSet,
			HashMap<String, HashSet<String>> toUpdate, Stack<String> visited) {
		if (visited.contains(currentNode)) {
			return followSet.get(currentNode);
		}
		visited.push(currentNode);
		Set<String> currSet = new HashSet<>();
		for (String union : toUpdate.get(currentNode)) {
			if (toUpdate.containsKey(union))
				currSet.addAll(followHelper(union, followSet, toUpdate, visited));
			else
				currSet.addAll(followSet.get(union));
		}
		if (followSet.get(currentNode) == null) {
			System.out.println('"' + currentNode + '"');
			System.exit(1);
		}
		followSet.get(currentNode).addAll(currSet);
		currSet.addAll(followSet.get(currentNode));
		return currSet;
	}

	/**
	 * Genera una {@link utils.grammar.Grammar gramática} a partir de un fichero de
	 * texto sin formato. El fichero debe incluir la gramática escrita en notación
	 * BNF separada por flechas y cada símbolo debe estar separado por al menos un
	 * espacio (la secuencia {@code EXPR -> abb} reconocerá EXPR como un no terminal
	 * y abb en su conjunto como un símbolo terminal). Se pueden hacer comentarios
	 * en dichos ficheros, el
	 * formato de un comentario es de cuatro barras seguidas: {@code ////comment}.
	 * <p>
	 * Se debe usar una función para asociar los símbolos terminales a su respectivo
	 * valor como objeto en java.
	 * <p>
	 * El valor vacío (epsilon o lambda) viene definido por
	 * {@link utils.grammar.production.Production#EMPTY Production.EMPTY} y su valor
	 * por defecto es la palabra reservada "Lambda". Por lo que una producción vacía
	 * se verá como: {@code S -> lambda}.
	 * <ul>
	 * <li><b>Ejemplo de formato:</b></li>
	 * </ul>
	 * {@snippet : 
	 * S -> a A
	 * A -> b C
	 * A -> lambda
	 * C -> d E
	 * E -> f G
	 * G -> h
	 * }
	 * <ul>
	 * <li><b>Ejemplos de uso:</b>
	 * <ul>
	 * <li>
	 * 
	 * <pre>
	 * {@code
	 * Grammar<Token<String, String>> grammar = Grammars.parseFile(new File("/path/to/file.txt"),
	 * 		ts -> new Token(ts, ""));
	 * }
	 * </pre>
	 * 
	 * </li>
	 * <li>
	 * 
	 * <pre>
	 * {@code
	 * Grammar<Void> grammar = Grammars.parseFile(new File("/path/to/file.txt"), null);
	 * }
	 * </pre>
	 * 
	 * </li>
	 * <li>
	 * 
	 * <pre>
	 * {@code
	 * Grammar<Integer> grammar = Grammars.parseFile(new File("/path/to/file.txt"), Integer::valueOf);
	 * }
	 * </pre>
	 * 
	 * </li>
	 * </ul>
	 * </li>
	 * </ul>
	 * 
	 * @param <E>       Cualquier objeto de java para asociar con los no
	 *                  terminales.
	 * @param f         Fichero con la gramática.
	 * @param asociator Función que se aplica a la hora de generar la gramática
	 *                  para
	 *                  asociar los símbolos terminales (entrada de la función como
	 *                  {@code String}) con objetos en java (salida de la función).
	 *                  El resultado será un mapa con los terminales como clave y
	 *                  el
	 *                  objeto asociado como valor (ts -> Obj). Esta función NO
	 *                  debe
	 *                  devolver el valor nulo que ya está asignado por defecto al
	 *                  símbolo vacío "Lambda" en el {@link
	 *                  utils.grammar.production.Production autómata de la
	 *                  producción}.
	 * @return Una gramática con sus respectivas producciones.
	 */
	public static <E> Grammar<E> parseFile(File f, Function<String, E> asociator) {
		if (asociator == null)
			return parseFile(f);
		try {
			BufferedReader r = new BufferedReader(new FileReader(f));
			String line = "";
			HashSet<String> nonTerminal = new HashSet<>();
			HashSet<String> symbols = new HashSet<>();
			HashSet<String> terminals;
			Hashtable<String, E> terminalProds = new Hashtable<>();
			List<Pair<String, List<String>>> productions = new ArrayList<>();
			String axiome = null;
			int i = 0;

			while ((line = r.readLine()) != null) {
				line = line.contains("//" + "//") ? line.split("//" + "//")[0] : line;

				if (!line.trim().isEmpty()) {
					if (line.contains("->")) {
						String left = line.split("->")[0].trim();
						left = left.trim();
						if (!left.isEmpty()) {
							axiome = axiome == null ? left : axiome;
							nonTerminal.add(left);
							symbols.add(left);
							line = line.split("->")[1];
							ArrayList<String> right = new ArrayList<>();
							String[] aux = line.split(" ");
							for (String str : aux) {
								if (!str.trim().isEmpty())
									right.add(str.trim());
							}

							if (!right.isEmpty()) {
								productions.add(new Pair<String, List<String>>(left, right));
								symbols.addAll(right);
							}
						}
					}
				} else {
					r.close();
					throw new IllegalClassFormatException(
							"The grammar file contains an unrecognizable line pattern in line " + i
									+ ".\n\tError while parsing \"" + line + "\"");
				}
				i++;
			}
			r.close();
			terminals = Stream.concat(nonTerminal.stream(), symbols.stream())
					.collect(Collectors.groupingBy(Function.identity(), Collectors.counting())).entrySet().stream()
					.filter(e -> e.getValue() == 1).map(Map.Entry::getKey)
					.collect(Collectors.toCollection(HashSet::new));
			terminals.forEach((str) -> {
				terminalProds.put(str, asociator.apply(str));
			});
			return new Grammar<>(terminalProds, nonTerminal, productions, axiome);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public static Grammar<String> parseGrammar(File f) {
		try {
			BufferedReader r = new BufferedReader(new FileReader(f));
			String line = "";
			HashSet<String> nonTerminalProds = new HashSet<>();
			Hashtable<String, String> terminalProds = new Hashtable<>();
			List<Pair<String, List<String>>> productions = new ArrayList<>();
			String axiome = null;

			while ((line = r.readLine()) != null) {
				line = line.contains("//" + "//") ? line.split("//" + "//")[0] : line;
				// line = line.contains("//") ? line.split("//")[0] : line;
				line = line.trim();

				if (line.isEmpty()) {
					continue;
				}

				if (line.contains("NoTerminales")) {
					line = line.split(" = ", 2)[1];
					line = line.substring(line.indexOf("{ ") + 1, line.lastIndexOf('}'));
					String[] terminal = line.split(" ");
					for (String current : terminal) {
						if (!current.trim().isEmpty())
							nonTerminalProds.add(current.trim());
					}
				} else if (line.contains("Terminales")) {
					if (!line.matches("Terminales\\h*=\\s*\\{.*\\}\\s*")) {
						r.close();
						throw new RuntimeException("Illegal pattern found while searching for \"" + line + '"');
					}
					line = line.split("=", 2)[1];
					line = line.substring(line.indexOf("{ ") + 1, line.lastIndexOf('}'));
					String[] terminal = line.split(" ");
					for (String current : terminal) {
						if (!current.trim().isEmpty())
							terminalProds.put(current.trim(), current.trim());
					}
				} else if (line.contains("Axioma") && axiome == null) {
					line = line.split(" = ")[1];
					axiome = line.trim();
				} else if (!line.trim().isEmpty()) {
					if (line.contains("->")) {
						String left = line.split(" -> ")[0].trim();
						left = left.trim();
						line = line.split(" -> ")[1];
						ArrayList<String> right = new ArrayList<String>(Arrays.asList(line.split(" ")));
						// right.replaceAll((str) -> {
						// return str.trim();
						// });
						for (int i = 0; i < right.size(); i++) {
							if (right.get(i).trim().isEmpty())
								right.remove(i--);
							else {
								right.add(i, right.remove(i).trim());
							}
						}
						productions.add(new Pair<String, List<String>>(left, right));
					}
				}
			}
			r.close();
			return new Grammar<>(terminalProds, nonTerminalProds, productions, axiome);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	/**
	 * Hace exáctamente lo mismo que
	 * {@link utils.grammar.Grammars#parseFile(File, Function) parseFile(File f,
	 * null)}.
	 * 
	 * @param <E> Cualquier objeto de java para asociar con los no terminales. Serán
	 *            reemplazadas por instancias genéricas de tipo Object.
	 * @param f   Fichero con la gramática.
	 * @return Una gramática con sus respectivas producciones.
	 */
	@SuppressWarnings("unchecked")
	public static <E> Grammar<E> parseFile(File f) {
		try {
			// Function<String, E> asociator = o -> ;
			BufferedReader r = new BufferedReader(new FileReader(f));
			String line = "";
			HashSet<String> nonTerminal = new HashSet<>();
			HashSet<String> symbols = new HashSet<>();
			HashSet<String> terminals;
			Hashtable<String, E> terminalProds = new Hashtable<>();
			List<Pair<String, List<String>>> productions = new ArrayList<>();
			String axiome = null;
			int i = 0;

			while ((line = r.readLine()) != null) {
				line = line.contains("//" + "//") ? line.split("//" + "//")[0] : line;

				if (!line.trim().isEmpty()) {

					if (line.contains("->")) {
						String left = line.split("->")[0].trim();
						left = left.trim();
						if (!left.isEmpty()) {
							axiome = axiome == null ? left : axiome;
							nonTerminal.add(left);
							symbols.add(left);
							line = line.split("->")[1];
							ArrayList<String> right = new ArrayList<>();
							String[] aux = line.split(" ");
							for (String str : aux) {
								if (!str.trim().isEmpty())
									right.add(str.trim());
							}

							if (!right.isEmpty()) {
								productions.add(new Pair<String, List<String>>(left, right));
								symbols.addAll(right);
							}
						}
					} else {
						r.close();
						throw new IllegalClassFormatException(
								"The grammar file contains an unrecognizable line pattern in line " + i
										+ ".\n\tError while parsing \"" + line + "\"");
					}
				}
				i++;
			}
			r.close();
			terminals = Stream.concat(nonTerminal.stream(), symbols.stream())
					.collect(Collectors.groupingBy(Function.identity(), Collectors.counting())).entrySet().stream()
					.filter(e -> e.getValue() == 1).map(Map.Entry::getKey)
					.collect(Collectors.toCollection(HashSet::new));
			terminals.forEach((str) -> {
				terminalProds.put(str, (E) new Object());
			});
			return new Grammar<>(terminalProds, nonTerminal, productions, axiome);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	@SuppressWarnings("unchecked")
	public static <E> Grammar<E> parseFile(String[] g, Function<String, E> asociator) {
		Function<String, E> innerAssociator = Optional.ofNullable(asociator).orElse(s -> (E) new Object());

		HashSet<String> nonTerminal = new HashSet<>();
		HashSet<String> symbols = new HashSet<>();
		HashSet<String> terminals;
		Hashtable<String, E> terminalProds = new Hashtable<>();
		List<Pair<String, List<String>>> productions = new ArrayList<>();
		String axiome = null;
		int i = 0;
		for (String line : g) {
			line = line.contains("//" + "//") ? line.split("//" + "//")[0] : line;

			if (!line.trim().isEmpty()) {
				if (line.contains("->")) {
					String left = line.split("->")[0].trim();
					left = left.trim();
					if (!left.isEmpty()) {
						axiome = axiome == null ? left : axiome;
						nonTerminal.add(left);
						symbols.add(left);
						line = line.split("->")[1];
						ArrayList<String> right = new ArrayList<>();
						String[] aux = line.split(" ");
						for (String str : aux) {
							if (!str.trim().isEmpty())
								right.add(str.trim());
						}

						if (!right.isEmpty()) {
							productions.add(new Pair<String, List<String>>(left, right));
							symbols.addAll(right);
						}
					}
				}
			} else {
				throw new IllegalArgumentException(
						"The grammar file contains an unrecognizable line pattern in line " + i
								+ ".\n\tError while parsing \"" + line + "\"");
			}
			i++;
		}
		terminals = Stream.concat(nonTerminal.stream(), symbols.stream())
				.collect(Collectors.groupingBy(Function.identity(), Collectors.counting())).entrySet().stream()
				.filter(e -> e.getValue() == 1).map(Map.Entry::getKey)
				.collect(Collectors.toCollection(HashSet::new));
		terminals.forEach((str) -> {
			terminalProds.put(str, innerAssociator.apply(str));
		});
		return new Grammar<>(terminalProds, nonTerminal, productions, axiome);
	}
}
