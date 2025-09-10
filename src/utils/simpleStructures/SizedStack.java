package utils.simpleStructures;

import java.util.Collections;
import java.util.Stack;

/**
 * <h4 lang="es">ES</h4>
 * <p lang="es">
 * Estructura de datos sencilla que simula una pila con diferentes tamaños
 * fictícios. Su implementación se hace con dos pilas: una que guarda elementos y
 * otra enteros que representan el tamaño de estos elementos. Esta estructura
 * sirve para simular una pila que maneja memoria manualmente sin los perjuicios
 * que esto conlleva
 * </p>
 * <h4 lang="en">EN</h4>
 * <p lang="en">
 * A simple data structure that simulates a stack with different fictitious
 * sizes. Its implementation consists of two stacks: one that stores elements
 * and the other that stores integers representing the size of those elements.
 * This structure can be used to simulate a stack that manually manages memory
 * without the associated drawbacks of doing so.
 * </p>
 */
public class SizedStack<E> {
	private Stack<E> elems;
	private Stack<Integer> sizes;

	public SizedStack() {
		elems = new Stack<>();
		sizes = new Stack<>();
		sizes.push(0);
	}

	public E push(E elem, int size) {
		if (size <= 0)
			throw new IllegalArgumentException("Size must be greater than 0");
		int totalSize = sizes.pop();
		sizes.push(totalSize);
		totalSize += size;
		sizes.push(totalSize);
		return elems.push(elem);
	}

	public E get(int pos) {
		if (pos < 0 || pos >= sizes.peek()) {
			throw new IndexOutOfBoundsException("Position index " + pos + " out of bounds for range " + sizes.peek());
		}
		int i = Collections.binarySearch(sizes, pos);
		if (i >= 0) {
			return elems.get(i);
		}
		return null;
	}

	public int getPos(int index) {
		return sizes.elementAt(index);
	}

	public int size() {
		return elems.size();
	}

	public int totalSize() {
		return sizes.peek();
	}

	public E pop() {
		sizes.pop();
		return elems.pop();
	}

	public E peek() {
		return elems.peek();
	}

	/**
	 * <h4>ES</h4>
	 * <p lang="es">
	 * Añade el elemento en la posición dada con el tamaño especificado (ver
	 * {@link utils.simpleStructures.SizedStack#getPos(int) getPos(int index) :
	 * int}). La acción toma una complejidad O(n) para cambiar los tamaños y
	 * O(log(n)) para buscar el índice esperado.
	 * </p>
	 * <h4>EN</h4>
	 * <p lang="en">
	 * Adds the element at the given position (position must be a size, not an
	 * index, see {@link utils.simpleStructures.SizedStack#getPos(int) getPos(int
	 * index) : int}). This actions takes an O(n) complexity to update the sizes of
	 * the next elements in the stack and a O(log(n)) to find the index for pos
	 * </p>
	 * <b>ES / EN</b>
	 * 
	 * @param elem
	 *             <ul>
	 *             <li lang="es">El elemento que se desea insertar</li> /
	 *             <li lang="en">The element to insert</li>
	 *             </ul>
	 * @param size
	 *             <ul>
	 *             <li lang="es">El tamaño de este elemento en la pila</li> /
	 *             <li lang="en">The size of {@code elem} in the stack</li>
	 *             </ul>
	 * @param pos
	 *             <ul>
	 *             <li lang="es">El desplazamiento donde se desea insertar el
	 *             elemento (debe estar alineado con los desplazamientos)</li> /
	 *             <li lang="en"></br>
	 *             The position of the element to insert. Must be a valid
	 *             position (aligned)</li>
	 *             </ul>
	 * @throws IndexOutOfBoundsException
	 *                                   <ul>
	 *                                   <li lang="es"><span lang="es">Si la
	 *                                   posición está fuera del rango válido
	 *                                   ({@code pos < 0 || pos > this.totalSize()})</span>
	 *                                   /</li>
	 *                                   <li lang="en"><span lang="en">If the given
	 *                                   position is outside the valid range
	 *                                   ({@code pos < 0 || pos > this.totalSize()})</span></li>
	 *                                   </ul>
	 * @throws IllegalArgumentException
	 *                                   <ul>
	 *                                   <li lang="es"><span lang="es">Si la
	 *                                   posición está solapada con la de otro
	 *                                   elemento. Por ejemplo, si hay un elemento
	 *                                   de la posición 0 a la 3 se debe añadir en
	 *                                   la posición 0 o en la posición 4 y nunca en
	 *                                   el rango intermedio</span> /</li>
	 *                                   <li lang="en"><span lang="en">If the given
	 *                                   position is in conflict with the range of
	 *                                   other element. For example, if there's an
	 *                                   element from 0 to 3 then the valid
	 *                                   positions to insert an element before or
	 *                                   after such element are 0 or 4 respectively,
	 *                                   but never in the intermediate
	 *                                   range.</span></li>
	 *                                   </ul>
	 */
	public void addAt(E elem, int size, int pos) {
		if (pos < 0 || pos > sizes.peek())
			throw new IndexOutOfBoundsException("Position index " + pos + " out of bounds for range " + sizes.peek());
		int i = Collections.binarySearch(sizes, pos);
		if (i < 0)
			throw new IllegalArgumentException("Conflict between given position " + pos
					+ " and a current element.\n The elements added should not split other elements already in the stack.");
		elems.insertElementAt(elem, i);
		int lastSize = sizes.get(i);
		sizes.add(i++, lastSize);
		while (i < sizes.size() - 1) {
			lastSize = sizes.get(i) + size;
			sizes.set(i++, lastSize);
		}
		int totalSize = sizes.pop();
		totalSize += size;
		sizes.push(totalSize);
	}

	/**
	 * <h4>ES</h4>
	 * <p lang="es">
	 * Establece el elemento en la posición dada. Este método, a diferencia de
	 * {@link utils.simpleStructures.SizedStack#addAt(Object, int, int) addAt(...)},
	 * reemplaza el elemento que haya en la posición dada. si la posición no está
	 * alineada no lanza ninguna excepción; simplemente busca el elemento de la
	 * posición alineada inmediatamente anterior.
	 * </p>
	 * <h4>EN</h4>
	 * <p lang="en">
	 * Sets the element at the given position. This method, unlike
	 * {@link utils.simpleStructures.SizedStack#addAt(Object, int, int) addAt(...)},
	 * replaces the element at the given position. If the position is unaligned, it
	 * doesn't throw an exception; it simply finds the element at the immediately
	 * preceding aligned position.
	 * </p>
	 * <b>ES / EN</b>
	 * 
	 * @param elem
	 *             <ul>
	 *             <li lang="es">El elemento que se desea colocar</li> /
	 *             <li lang="en">The element to set</li>
	 *             </ul>
	 * @param pos
	 *             <ul>
	 *             <li lang="es">El desplazamiento donde se desea insertar el
	 *             elemento (sin necesidad de estar alineado)</li> /
	 *             <li lang="en"></br>
	 *             The position of the element to set</li>
	 *             </ul>
	 * @return
	 *         <ul>
	 *         <li lang="es">El elemento anterior que ha sido reemplazado en la
	 *         pila</li> /
	 *         <li lang="en"></br>
	 *         The previous element that had been replaced in the stack</li>
	 *         </ul>
	 * @throws IndexOutOfBoundsException
	 *                                   <ul>
	 *                                   <li lang="es"><span lang="es">Si la
	 *                                   posición está por encima del tamaño de la
	 *                                   pila o menor que 0
	 *                                   ({@code pos < 0 || pos >= this.totalSize()})</span>
	 *                                   /</li>
	 *                                   <li lang="en"><span lang="en">If the given
	 *                                   position is outside the valid range
	 *                                   ({@code pos < 0 || pos >= this.totalSize()})</li>
	 *                                   </ul>
	 */
	public E setElem(E elem, int pos) {
		if (pos < 0 || pos >= sizes.peek())
			throw new IndexOutOfBoundsException("Position index " + pos + " out of bounds for range " + sizes.peek());
		int i = Collections.binarySearch(sizes, pos);
		if (i < 0)
			i = -(i + 2);
		return elems.set(i, elem);
	}

	@Override
	public String toString() {
		int max = 15;
		StringBuilder sb = new StringBuilder();
		for (int i = elems.size() - 1; i >= 0; i--) {
			int startIndex = sizes.get(i);
			int size = (i < elems.size() - 1) ? sizes.get(i + 1) - startIndex : sizes.peek() - startIndex;
			sb.append("-------- ").append(startIndex + size).append(" -------- index: ").append(i)
					.append("; size: ").append(size).append("; position: ").append(startIndex).append("\n");
			int j;
			for (j = 0; j < size && j < max; j++) {
				sb.append("[\t X \t]\n");
			}
			if (j == max && j < size)
				sb.append("... +" + (size - j) + "\n");
			sb.append("Elem: ");
			sb.append(elems.get(i).toString());
			sb.append("\n");
		}
		sb.append("-------- 0 --------\n");
		return sb.toString();
	}

	public static void main(String[] args) {
		SizedStack<String> s = new SizedStack<>();
		s.push("hola", 4);
		s.push("a", 1);
		s.push("bc", 27);
		s.addAt("hola que tal", "hola que tal".length(), s.totalSize());
		s.setElem("1", 2);
		System.out.println(s.toString());
		// ArrayList<Integer> l = new ArrayList<>();
		// l.add(0);
		// l.add(4);
		// l.add(7);
		// int i = Collections.binarySearch(l, 1);
		// if (i < 0)
		// i = -(i + 2);
		// System.out.println(l.get(i));
	}
}
