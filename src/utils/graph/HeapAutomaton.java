package utils.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

import utils.annotations.UnsafeMethod;
import utils.simpleStructures.Pair;

public class HeapAutomaton<E, C> extends ArrayAutomaton<E, C> {
    private HashMap<E, ArrayList<Integer>> heap;
    private HashMap<String, Pair<Integer, E>> labels;

    public HeapAutomaton() {
        super(0);
        heap = new HashMap<>(50);
    }

    public HeapAutomaton(boolean labeled) {
        super(0);
        heap = new HashMap<>(50);
        if (labeled)
            labels = new HashMap<>(50);
    }

    @Override
    public int addState(E elem, boolean isFinal) {
        if (labeled()) {
            return -1;
        }
        int aux = super.addState(elem, isFinal);
        if (!heap.containsKey(elem))
            heap.put(elem, new ArrayList<>());
        var list = heap.get(elem);
        if (!list.contains(aux))
            list.add(-(Collections.binarySearch(list, aux) + 1), aux);
        return aux;
    }

    public boolean addConnection(String fromState, String toState, Predicate<C> cond) {
        if (!labeled())
            throw new UnsupportedOperationException("This automaton is not labeled.");
        return super.addConnection(indexOf(fromState), indexOf(toState), cond);
    }

	// TODO... documentar
	/**
	 * 
	 * @param label
	 * @param elem
	 * @param isFinal
	 * @return
	 */
    public int addLabeledState(String label, E elem, boolean isFinal) {
        if (!labeled() && labels.containsKey(label)) {
            throw new IllegalArgumentException("Labels must not be repeated in a labeled automaton.");
        }
        int aux = super.addState(elem, isFinal);
        if (!heap.containsKey(elem))
            heap.put(elem, new ArrayList<>());
        var list = heap.get(elem);
        if (!list.contains(aux))
            list.add(-(Collections.binarySearch(list, aux) + 1), aux);
        if (labels == null)
            return aux;
        labels.put(label, new Pair<Integer, E>(aux, elem));
        return aux;
    }

    public ArrayList<Integer> indexesOf(E elem) {
        return heap.get(elem);
    }

    /**
     * Devuelve el index del estado nombrado con la etiqueta "label".
     * 
     * @param label Etiqueta del nodo que se desea encontrar
     * @return La posición del nodo o -1 si no se encuentra.
     * @throws java.lang.UnsupportedOperationException Si el autómata no está
     *                                                 etiquetado.
     */
    public int indexOf(String label) {
        if (labels == null)
            throw new UnsupportedOperationException("This automaton is not labeled.");
        var aux = labels.get(label);
        if (aux != null)
            return aux.getLeft();
        return -1;
    }

    public List<String> adjacentLabels() {
        if (!labeled())
            throw new UnsupportedOperationException("This automaton is not labeled.");
        List<String> res = new ArrayList<>();
        List<Integer> adjacent = this.adjacentIndexes();
        HashMap<Integer, String> learner = new HashMap<>();
        for (Integer i : adjacent) {
            if (learner.get(i) != null)
                res.add(learner.get(i));
            else
                for (Map.Entry<String, Pair<Integer, E>> entry : labels.entrySet()) {
                    if (i == entry.getValue().getLeft())
                        res.add(entry.getKey());
                    learner.put(entry.getValue().getLeft(), entry.getKey());
                }
        }
        return res;
    }

    public boolean labeled() {
        return labels != null;
    }

    public void setInitState(String state) {
        int i;
        if (!labeled())
            throw new UnsupportedOperationException("This automaton is not labeled.");
        if ((i = indexOf(state)) == -1)
            throw new IllegalArgumentException("Label \"" + state + "\" is not a current label for any added states.");
        super.setInitState(i);
    }

    @Override
    public String toString() {
        if (!labeled())
            return super.toString();
        TreeMap<Integer, Pair<String, E>> reverseLabels = new TreeMap<>();
        labels.forEach((s, p) -> {reverseLabels.put(p.getLeft(), new Pair<>(s, p.getRight()));});
        StringBuffer res = new StringBuffer();
        StringBuffer end = new StringBuffer();
        reverseLabels.forEach((i, p) -> {
            String l = p.getRight() == null? "[" + p.getLeft() + ", " + i + "] -> {null}\n" : "[" + p.getLeft() + ", " + i + "] -> {" + p.getRight().toString() + "}\n";
            int current = setCurrentState(i);
            String aux;
            if (isFinal())
                aux = "(([" + p.getLeft() + ", " + i + "])):";
            else if (initState == i)
                aux = "->[" + p.getLeft() + ", " + i + "]:";
            else 
                aux = "[" + p.getLeft() + ", " + i + "]:";
            setCurrentState(current);
            end.append(l);
            var adjacent = adjacentIndexes(i);
            for (Integer a : adjacent) {
                aux += "\t[" + reverseLabels.get(a).getLeft() + ", " + a + "]";
            }
            aux += "\n------------------------------ ------------------------------\n";
            res.append(aux);
        });
        res.append("LIST NODE -> ELEM:\n\n");
        res.append(end);
        return res.toString();
    }

    /**
     * FIXME: UNSAFE METHOD if E is changed then the original E element will be changed in the labeled map as well...
     * @return El mapa con las etiquetas y su respectivo elemento.
     */
    @UnsafeMethod
    protected Map<String, E> labels() {
        if (!labeled())
            throw new UnsupportedOperationException("This automaton is not labeled.");
        Map<String, E> res = new HashMap<>();
        for (String s : labels.keySet()) {
            res.put(s, labels.get(s).getRight());
        }
        return res;
    }
}
