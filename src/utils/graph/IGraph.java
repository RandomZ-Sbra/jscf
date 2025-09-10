package utils.graph;

import java.util.List;

import utils.simpleStructures.TreeNode;
import utils.simpleStructures.Pointer;

public interface IGraph<E> {
    public Pointer<? extends TreeNode<E>> currentNode();
    public List<? extends Pointer<E>> adjacentNodes();
}
