package utils.simpleStructures;

import java.util.HashMap;

public class TrieNode<E> extends Pair<E, Boolean> {
    private HashMap<E, TrieNode<E>> children = new HashMap<>();

    public TrieNode() {
        super(null, false);
    }

    public TrieNode(E elem){
        super(elem, false);
    }

    public HashMap<E, TrieNode<E>> getChildren() {
        return children;
    }

    public void setChildren(HashMap<E, TrieNode<E>> children) {
        this.children = children;
    }

    public boolean isLeaf() {
        return getRight();
    }

    public void setLeaf(boolean isLeaf) {
        setRight(isLeaf);
    }

    public boolean isExternal() {
        return children.isEmpty();
    }

    public E getElem() {
        return getLeft();
    }
}
