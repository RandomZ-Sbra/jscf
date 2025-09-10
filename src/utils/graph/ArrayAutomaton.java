package utils.graph;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import utils.simpleStructures.Pair;

/**
 * Una implementación de gráfos conexos direccionados. Cada nodo es representado
 * por un objeto y dentro de cada nodo hay un elemento.
 */
public class ArrayAutomaton<E, C> implements Automaton {
	private NavigableArrayGraph<Pair<E, Boolean>> automaton;
	private Hashtable<Integer, Hashtable<Integer, Predicate<C>>> conditions; // fromState test all conditions to go
																				// toState
	private boolean[] autoconnected;
	public final int initState;

	public ArrayAutomaton(int initState) {
		automaton = new NavigableArrayGraph<>(10, true, false, 0);
		conditions = new Hashtable<>(10);
		autoconnected = new boolean[10];
		this.initState = initState;
	}

	/**
	 * Añade la conexión direccionada entre dos nodos ya inicializados. La conexión
	 * debe ir junto a una condición para poder avanzar al siguiente estado.
	 * 
	 * @param fromState Estado origen.
	 * @param toState   Estado destino.
	 * @param cond      Condición que debe cumplirse para poder moverse al estado
	 *                  concretado. Si se pasa {@code null} se interpretará una
	 *                  condición del tipo {@code c -> return true;}.
	 * @return {@code true} si se pudo realizar la conexión o {@code false} en caso
	 *         contrario.
	 * @see utils.graph.NavigableArrayGraph#addConnection
	 * @see utils.graph.ArrayAutomaton#addState
	 */
	public boolean addConnection(int fromState, int toState, Predicate<C> cond) {
		if (cond == null)
			cond = o -> true;
		if (fromState == toState) {
			while (fromState >= autoconnected.length)
				autoconnected = Arrays.copyOf(autoconnected, autoconnected.length * 2);
			autoconnected[fromState] = true;
		} else if (!automaton.addConnection(fromState, toState, toState))
			return false;
		if (!conditions.containsKey(fromState)) {
			conditions.put(fromState, new Hashtable<>(5));
		}
		conditions.get(fromState).put(toState, cond);
		return true;
	}

	/**
	 * Añade un estado válido al autómata. este estado estará inicialmente sin
	 * ninguna conexión.
	 * 
	 * @param elem    Elemento que contiene este estado para devolver con
	 *                {@link utils.graph.ArrayAutomaton#getElement getElement()}.
	 * @param isFinal Declara si el nodo es final o no, modificable con
	 *                {@link utils.graph.ArrayAutomaton#setFinal(boolean)
	 *                setFinal(boolean isFinal)}.
	 * @return El índice del nuevo estado.
	 */
	public int addState(E elem, boolean isFinal) {
		int aux = automaton.addNode(new Pair<>(elem, isFinal));
		return aux;
	}

	/**
	 * Indica el estado actual del puntero.
	 * 
	 * @return el índice del estado actual del puntero.
	 */
	public int currentState() {
		return automaton.getCurrent();
	}

	/**
	 * Devuelve el elemento contenido en el estado actual del puntero.
	 * 
	 * @return elento actual en el que se situa el puntero.
	 * @see utils.graph.ArrayAutomaton#currentState
	 */
	public E getElement() {
		return Optional.ofNullable(automaton.value().elem()).orElse(new Pair<>(null, null)).getLeft();
	}

	/**
	 * Devuelve la condición entre un estado a y un estado b si ambos son conexos.
	 * 
	 * @param fromIndex Índice de estado origen.
	 * @param toIndex   Índice de estado destino.
	 * @return la condición ({@link java.util.function.Predicate Predicado}) para ir
	 *         de un estado a otro o {@code null} si no son conexos.
	 */
	public Predicate<C> getCondition(int fromIndex, int toIndex) {
		if (conditions.get(fromIndex) != null)
			return conditions.get(fromIndex).get(toIndex);
		return null;
	}

	/**
	 * Indica si el estado actual donde se encuentra el puntero es un estado final.
	 * 
	 * @return {@code true} si es un estado final o {@code fales} en caso contrario.
	 */
	public boolean isFinal() {
		return Optional.ofNullable(automaton.value().elem()).orElse(new Pair<>(null, false)).getRight();
	}

	/**
	 * Genera una lista de los índices de estados adjacentes (conexos directamente)
	 * al estado actual del puntero.
	 * 
	 * @return Lista ordenada con todos los índices de estados adyacentes.
	 */
	public List<Integer> adjacentIndexes() {
		return conditions.get(currentState()).keySet().stream().sorted().toList();
	}

	/**
	 * Genera una lista de los índices de estados adjacentes (conexos directamente)
	 * al estado del index.
	 * 
	 * @param from Nodo orígen desde donde se devuelve la lista de estados
	 *             adyacentes.
	 * @return Lista ordenada con todos los índices de estados adyacentes.
	 */
	public List<Integer> adjacentIndexes(int from) {
		var aux = conditions.get(from);
		if (aux == null)
			return new LinkedList<>();
		return aux.keySet().stream().sorted().toList();
	}

	public boolean tryNavigate(int toIndex, C toTest) {
		if (!(toIndex == currentState() && autoconnected[toIndex]) && !automaton.currentAdjacent(toIndex))
			return false;
		if (conditions.get(currentState()) != null && conditions.get(currentState()).get(toIndex).test(toTest))
			return automaton.goToNode(toIndex);
		return false;
	}

	public void setCondition(int fromState, int toState, Predicate<C> cond) {
		int current = automaton.setCurrent(toState);
		if (!automaton.currentAdjacent(toState)) {
			automaton.setCurrent(toState);
			return;
		}
		automaton.setCurrent(current);
		conditions.get(fromState).put(toState, cond);
	}

	/**
	 * Obtiene el elemento del nodo especificado.
	 * 
	 * @param index
	 * @return
	 */
	public E getElem(int index) {
		int aux = automaton.setCurrent(index);
		var res = automaton.value().elem().getLeft();
		automaton.setCurrent(aux);
		return res;
	}

	public void setFinal(int index, boolean isFinal) {
		int current = automaton.setCurrent(index);
		automaton.value().elem().setRight(isFinal);
		automaton.setCurrent(current);
	}

	public void setInitState(int initState) {
		if (initState < 0)
			throw new IllegalArgumentException("Cannot set initial state to negative value. States are >= 0.");
		try {
			Field f = this.getClass().getField("initState");
			f.setAccessible(true);
			f.set(this, initState);
			f.setAccessible(false);
			automaton.setCurrent(initState);
		} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
			e.printStackTrace();
		}
	}

	public int reset() {
		return automaton.setCurrent(initState);
	}

	/**
	 * Marca el nodo actual en el que se encuentra el puntero como final.
	 * 
	 * @param isFinal {@code true} si se desea marcar como estado final y
	 *                {@code false} en caso contrario.
	 * @see utils.graph.ArrayAutomaton#currentState
	 */
	@Override
	public void setFinal(boolean isFinal) {
		int current = automaton.setCurrent(currentState());
		automaton.value().elem().setRight(isFinal);
		automaton.setCurrent(current);
	}

	/**
	 * Mueve el puntero al nodo deseado sin importar si la conexión existe o si el
	 * nodo está
	 * inicializado. Hay que tener en cuenta que no se comprueba si el puntero está
	 * en un nodo
	 * válido de ninguna manera. Puede devolver
	 * {@link ArrayIndexOutOfBoundsException} u otras
	 * excepciones en las siguientes llamadas a otros métodos si no comprueban la
	 * validez de un nodo.
	 * 
	 * @param at Index del nodo al que se desea navegar.
	 * @return El index del nodo en el que estaba el puntero antes de invocar este
	 *         método.
	 */
	public int setCurrentState(int state) {
		return automaton.setCurrent(state);
	}

	@Override
	public String toString() {
		return automaton.toString();
	}
}
