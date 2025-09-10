package utils.graph;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.function.BiPredicate;

import utils.exceptions.NodeNotInitializedException;
import utils.simpleStructures.Pointer;

public class NavigableArrayGraph<E> {
    private int current;
    protected int firstFreeNode = 0;
    private int numOfNodes;
    private final boolean directed;
    private final boolean weighted;
    private Integer[][] weights;
    private final BiPredicate<Integer, Integer> weightCondition;
    private Pointer<E>[][] nodes;

    @SuppressWarnings("unchecked")
    public NavigableArrayGraph(int iniCap, boolean directed, boolean weighted, int iniNode) {
        if (iniCap < 1)
            throw new RuntimeException();
        if (weighted) {
            weights = new Integer[iniCap][iniCap];
        }
        this.weighted = weighted;
        this.directed = directed;
        numOfNodes = iniCap;
        current = iniNode;
        nodes = new Pointer[iniCap][iniCap];
        weightCondition = (o1, o2) -> {
            return (o2 - o1) >= 0;
        };
    }

    @SuppressWarnings("unchecked")
    public NavigableArrayGraph(int iniCap, boolean directed, int iniNode, BiPredicate<Integer, Integer> condition) {
        if (iniCap < 1)
            throw new RuntimeException();
        
        weights = new Integer[iniCap][iniCap];
        this.weighted = true;
        this.directed = directed;
        numOfNodes = iniCap;
        current = iniNode;
        nodes = new Pointer[iniCap][iniCap];
        weightCondition = condition;
    }

    /**
     * Establece una conexión entre nodo A y nodo B. Si el grafo tiene pesos entonces 
     * el peso será de 0 por defecto. Si el grafo es dirigido entonces el orden de 
     * los parámetros importa puesto que la conexión se hará desde el nodo {@code source}
     * hacia {@code destination} sin retorno.
     * @param source Nodo inicial desde donde se establece la conexión.
     * @param destination Nodo final hacia donde se establece la conexión.
     * @return {@code true} si se pudo realizar la conexión o {@code false} en caso contrario 
     * (nodos no inicializados con {@link utils.graph.NavigableArrayGraph#addNode(Object) addNode(E elem)}).
     * @throws ArrayIndexOutOfBoundsException si los nodos source o destination son mayores a la 
     * capacidad actual del gráfo.
     */
    public boolean addConnection(int source, int destination) {
        if (nodes[source][source] == null || nodes[destination][destination] == null)
            return false;
        if (weighted) {
            weights[source][destination] = 0;
            if (!directed)
                weights[destination][source] = 0;
        }
        nodes[source][destination] = nodes[destination][destination];
        if (!directed)
            nodes[destination][source] = nodes[source][source];
        return true;
    }

    /**
     * Establece una conexión entre nodo A y nodo B. Si el grafo es dirigido entonces el orden de 
     * los parámetros importa puesto que la conexión se hará desde el nodo {@code source}
     * hacia {@code destination} sin retorno.
     * @param source Nodo inicial desde donde se establece la conexión.
     * @param destination Nodo final hacia donde se establece la conexión.
     * @param weight Peso de la conexión si el nodo tiene pesos, en caso contrario el método no hace 
     * nada y será igual que usar 
     * {@link utils.graph.NavigableArrayGraph#addConnection(int, int) addConnection(int source, int destination)}.
     * 
     * @return {@code true} si se pudo realizar la conexión o {@code false} en caso contrario 
     * (nodos no inicializados con {@link utils.graph.NavigableArrayGraph#addNode(Object) addNode(E elem)}).
     * @throws ArrayIndexOutOfBoundsException si los nodos source o destination son mayores a la 
     * capacidad actual del gráfo.
     */
    public boolean addConnection(int source, int destination, int weight) {
        if (nodes[source][source] == null || nodes[destination][destination] == null)
            return false;
        if (weighted) {
            weights[source][destination] = weight;
            if (!directed)
                weights[destination][source] = weight;
        }
        nodes[source][destination] = nodes[destination][destination];
        if (!directed)
            nodes[destination][source] = nodes[source][source];
        return true;
    }

    protected boolean setNewNode(int node, E elem) {
        if (nodes[node][node] != null)
            return false;
        nodes[node][node] = Pointer.newPointer(elem);
        return true;
    }

    /**
     * Añade un nodo sin conexiones al gráfo. Se buscará el index del nodo libre más bajo.
     * 
     * @apiNote Este método se encarga de gestionar el espacio si no quedan más nodos en la 
     * matriz haciendo uso del método {@link utils.graph.NavigableArrayGraph#resize(int) 
     * resize(int newLength)} asignando {@code newLength} como current*2. Este método no es 
     * eficiente y se recomienda no hacer mucho uso del mismo. Esto puede corregirse usando 
     * una capacidad inicial en el constructor ajustada a los nodos que usará el programador.
     * 
     * @param elem Elemento que contendrá el nuevo nodo.
     * @return El index del nuevo nodo añadido que en caso de no haber huecos será uno más al 
     * anterior y en caso de nodos borrados que hayan dejado huecos será el index más bajo que 
     * hubiera libre.
     */
    public int addNode(E elem) {
        if (firstFreeNode >= numOfNodes)
            resize(numOfNodes*2);
        boolean b = setNewNode(firstFreeNode, elem);
        if (!b) {
            for (; firstFreeNode < nodes.length && nodes[firstFreeNode][firstFreeNode] != null; firstFreeNode++) {
                
            }
            addNode(elem);
        }
        return firstFreeNode;
    }

    /**
     * Mueve el puntero al nodo deseado sin importar si la conexión existe o si el nodo está 
     * inicializado. Hay que tener en cuenta que no se comprueba si el puntero está en un nodo 
     * válido de ninguna manera, usar con cuidado.
     * @param at Index del nodo al que se desea navegar.
     * @return El index del nodo en el que estaba el puntero antes de invocar este método.
     */
    public int setCurrent(int at) {
        int aux = current;
        current = at;
        return aux;
    }

    /**
     * Reajusta el elemento del nodo deseado.
     * @param node  Index del nodo que se desea cambiar, debe estar 
     *              {@link utils.graph.NavigableArrayGraph#addNode(Object) inicializado}.
     * @param elem  Nuevo elemento del nodo.
     * @return  El antiguo {@code elemento} que contenía el nodo.
     * @throws NodeNotInitializedException  Si el nodo no existe/no está inicializado.
     */
    public E setNode(int node, E elem) throws NodeNotInitializedException {
        if (node >= numOfNodes || nodes[node][node] == null)
            throw new NodeNotInitializedException();

        return nodes[node][node].point(elem);
    }

    /**
     * Elimina el nodo deseado.
     * @param node  Index del nodo que se desea borrar.
     * @return  El puntero al elemento del nodo borrado o {@code null} 
     * si el nodo indicado no existe o no está inicializado.
     */
    public Pointer<E> removeNode(int node) {
        if (node >= numOfNodes || nodes[node][node] == null) {
            return null;
        }
        Pointer<E> res = nodes[node][node];
        if (weighted)
            for (int i = 0; i < numOfNodes; i++) {
                nodes[i][node] = null;
                nodes[node][i] = null;
                weights[i][node] = null;
                weights[node][i] = null;
            }
        else
            for (int i = 0; i < numOfNodes; i++) {
                nodes[i][node] = null;
                nodes[node][i] = null;
            }
        firstFreeNode = firstFreeNode > node? node : firstFreeNode;
        return res;
    }

    /**
     * Intenta navegar desde el nodo actual hasta el nodo indicado. Si el gráfo 
     * está pesado entonces se comprueba la condición especificada con el peso "0".
     * @param to nodo al que se desea viajar.
     * @return {@code true} si se ha podido navegar con éxito al nodo indicado y 
     * {@code false} en caso contrario.
     */
    public boolean goToNode(int to) {
        if (nodes[current][to] == null)
            return false;
        if (weighted) {
            if (weightCondition.test(weights[current][to], 0))
                return false;
        }
        current = to;
        return true;
    }

    /**
     * Sets the pointer to the new index if and only if the condition is met by the
     * weight in a connection. If the graph is not {@code weighted} then it will act
     * as a normal {@link utils.graph.NavigableArrayGraph#goToNode(int) goToNode}
     * method.
     * 
     * @param to        index of the node to navigate (there must be a connection
     *                  between this node and {@code current} node).
     * @param condition condition to be met by the BiPredicate in this class.
     * @return {@code true} if the navigation to the node was possible and
     *         {@code false} otherwise.
     */
    public boolean goToNodeIfCondition(int to, int condition) {
        if (nodes[current][to] == null)
            return false;
        if (weighted) {
            if (weightCondition.test(weights[current][to], condition)) {
                current = to;
                return true;
            }
            return false;
        }
        current = to;
        return true;
    }

    /**
     * Reajusta el tamaño máximo del gráfo.
     * @apiNote Este método NO es eficiente y se recomienda no usarlo, si se va a disminuir 
     * el tamaño tener en cuenta que los nodos que no queden recogidos en la nueva longitud 
     * serán borrados por la implementación de 
     * {@link java.util.Arrays#copyOf(Object[], int) java.util.Arrays.copyOf(Object[], int)}.
     * El método ya es llamado por defecto si {@code addNode(E elem)} detecta que falt espacio 
     * en la matriz para agregar un nuevo nodo. No hay necesidad de llamar a este método para 
     * aumentar la longitud del gráfo a menos que se desee hacer de forma más eficiente que la 
     * dada por defecto o si se desea reajustar el tamaño por motivos de liberar espacio en memoria. 
     * Se recomienda conocer la implemenación del método 
     * {@link utils.graph.NavigableArrayGraph#addNode(Object) addNode(E elem)} para poder ajustar 
     * el tamaño de la matriz de forma eficiente.
     * @param newLength Nueva longitud de la matriz de nodos.
     */
    @SuppressWarnings("unchecked")
    public void resize(int newLength) {
        nodes = Arrays.copyOf(nodes, newLength);
        if (weighted) {
            weights = Arrays.copyOf(weights, newLength);
            weights = Arrays.copyOf(weights, newLength);
            for (int i = 0; i < nodes.length; i++) {
                nodes[i] = nodes[i] == null? new Pointer[newLength]: Arrays.copyOf(nodes[i], newLength);
                weights[i] = weights[i] == null? new Integer[newLength]: Arrays.copyOf(weights[i], newLength);
            }
        }
        else
        for (int i = 0; i < nodes.length; i++) {
            nodes[i] = nodes[i] == null? new Pointer[newLength]: Arrays.copyOf(nodes[i], newLength);
        }
        numOfNodes = newLength;
    }

    public int getNumOfNodes() {
        return numOfNodes;
    }

    /**
     * Devuelve el index del nodo actual según el puntero.
     * @return Index del puntero actual
     */
    public int getCurrent() {
        return current;
    }

    /**
     * Getter para sacar el {@link utils.simpleStructures.Pointer puntero} 
     * que apunta al elemento actual del nodo en el que se posiciona "{@code int currentNode}".
     * Se recomienda mirar que el puntero actual se encuentre en una posición válida del grafo 
     * si se ha usado el método {@link utils.graph.NavigableArrayGraph#setCurrent(int) setCurrent}.
     * @return Un {@code puntero} que apunta al elemento del nodo actual.
     */
    public Pointer<E> value() {
        return nodes[current][current];
    }

    /**
     * Gets the weight of the specified node. The cost is interpreted by the predicate within the class 
     * and can be set in the constructor, by default: 
     * 
     * <pre>{@code final BiPredicate<Integer, Integer> weightCondition = (o1, o2) -> {return (o2 - o1) >= 0;};</pre>
     * 
     * @param toNode index of the node (see {@link utils.graph.NavigableArrayGraph#getCurrent() getCurrent()} method).
     * </ul>
     * </ul>
     * @return the int representing the cost to go to the node or null if the graph is not weighted or the node in
     * the parameter is not adjacent.
     */
    public Integer getWeight(int toNode) {
        return weights[current][toNode];
    }

    public boolean setWeight(int toNode, int newWeight) {
        if(!this.currentAdjacent(toNode) || !weighted)
            return false;
        weights[current][toNode] = newWeight;
        if (!directed)
            weights[toNode][current] = newWeight;
        return true;
    }

    /**
     * Search for adjacent nodes.
     * @param node index of the node (see {@link utils.graph.NavigableArrayGraph#getCurrent() getCurrent()} method).
     * @return a {@link java.util.List List} of integers with the index of adjacent nodes.
     */
    public List<Integer> adjacentIndexes(int node) {
        LinkedList<Integer> res = new LinkedList<>();
        for (int i = 0; i < nodes.length; i++) {
            if (i != node && nodes[node][i] != null)
                res.add(i);
        }
        return res;
    }

    public boolean currentAdjacent(int toNode) {
        return this.nodes[current][toNode] != null;
    }

    public void printAdjacency() {
        StringBuilder aux = new StringBuilder("");
        for (int i = 0; i < firstFreeNode; i++) {
            aux.append(i + ": ");
            for (int j = 0; j < firstFreeNode; j++) {
                if (this.nodes[i][j] != null && j != i)
                    aux.append(j + " ");
            }
            System.out.println(aux.toString());
            aux.setLength(0);
        }
    }

    @Override
    public String toString() {
        StringBuilder aux = new StringBuilder("");
        for (int i = 0; i < firstFreeNode; i++) { // FIXME: si se quita un nodo el primer nodo libre no es el último...
            aux.append(i + ": ");
            for (int j = 0; j < firstFreeNode; j++) {
                if (this.nodes[i][j] != null && j != i)
                    aux.append(j + " ");
            }
            aux.append("\n");
        }
        return aux.toString();
    }

}
