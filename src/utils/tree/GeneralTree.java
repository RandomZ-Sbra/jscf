package utils.tree;

import java.util.LinkedList;

import utils.simpleStructures.TreeNode;
import utils.simpleStructures.Pointer;

public class GeneralTree<E> {
    private TreeNode<E> root;
    private Pointer<TreeNode<E>> position;

    public GeneralTree(E rootElem) {
        root = new TreeNode<>(rootElem);
        position = Pointer.newPointer(root);
    }

    public GeneralTree(TreeNode<E> treeNode) {
        TreeNode<E> parent = treeNode;
        while (parent.getParent() != null) {
            parent = parent.getParent();
        }
        root = parent;
		position = Pointer.newPointer(root);
    }

    public Pointer<TreeNode<E>> getPosition() {
        return position;
    }

    public Iterable<TreeNode<E>> children(Pointer<TreeNode<E>> pos) {
        LinkedList<TreeNode<E>> res = new LinkedList<>();
        TreeNode<E> current = pos.elem().getLeftChildren();
        while (current != null) {
            res.add(current);
            current = current.getRightSibling();
        }
        return res;
    }

	public Pointer<TreeNode<E>> gotoRoot() {
		position.point(root);
		return position;
	}
}
