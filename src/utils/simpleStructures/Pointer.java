package utils.simpleStructures;

public class Pointer<E> implements Point<E> {
    private E elem;

    public E elem() {
        return elem;
    }

    public E point(E newElem) {
        E aux = elem;
        elem = newElem;
        return aux;
    }

    public static <E> Pointer<E> newPointer(E elem) {
        return new TreeNode<>(elem);
    }
}
