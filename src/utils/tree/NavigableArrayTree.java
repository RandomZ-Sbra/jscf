package utils.tree;

import java.util.Arrays;
import java.util.Comparator;

import utils.exceptions.RootedTreeException;
import utils.simpleStructures.Pair;
import utils.simpleStructures.Pointer;

public class NavigableArrayTree<E> {
	private Pointer<E> current;
	private int currentNode = 0;
	private int firstFreeNode = 0;
	private Pointer<E>[][] treeMatrix;
	private Integer parent;
	// private Comparator<E> cmp;

	@SuppressWarnings("unchecked")
	public NavigableArrayTree(int iniCap) {
		if (iniCap <= 0) {
			throw new RuntimeException();
		}
		treeMatrix = new Pointer[iniCap][iniCap];
	}

	@SuppressWarnings("unchecked")
	public NavigableArrayTree(int iniCap, Comparator<E> cmp) {
		if (iniCap <= 0) {
			throw new RuntimeException();
		}
		treeMatrix = new Pointer[iniCap][iniCap];
		// this.cmp = cmp;
	}

	public void addRoot(E elem) throws RootedTreeException {
		parent = null;
		if (treeMatrix[0][0].point(elem) != null)
			throw new RootedTreeException();
		firstFreeNode++;
		current = treeMatrix[0][0];
	}

	public boolean addChildren(int parent, E elem) {
		if (parent < 0)
			throw new IllegalArgumentException("Parent must be allocated within a positive index...");
		if (firstFreeNode >= treeMatrix.length)
			resize(firstFreeNode * 2);
		// TODO...
		treeMatrix[firstFreeNode][firstFreeNode].point(elem);
		firstFreeNode++;
		return true;
	}

	@SuppressWarnings("unchecked")
	public void resize(int newLength) {
		treeMatrix = Arrays.copyOf(treeMatrix, newLength);
		for (int i = 0; i < treeMatrix.length; i++) {
			treeMatrix[i] = treeMatrix[i] == null ? new Pointer[newLength] : Arrays.copyOf(treeMatrix[i], newLength);
		}
	}

	public Pointer<E> value() {
		return current;
	}

	public Integer getParent() {
		return parent;
	}

	public int getCurrent() {
		return currentNode;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		boolean[] visited = new boolean[firstFreeNode];
		buildTreeString(sb, 0, 0, visited);
		return sb.toString();
	}

	private void buildTreeString(StringBuilder sb, int node, int depth, boolean[] visited) {
		if (node >= firstFreeNode || visited[node]) {
			return;
		}
		visited[node] = true;

		// Indent based on depth
		sb.append("  ".repeat(depth)).append("|- ");
		if (treeMatrix[node][node] != null) {
			sb.append(treeMatrix[node][node].elem()).append("\n");
		} else {
			sb.append("(null)\n");
		}

		// Recursively print children
		for (int i = 0; i < firstFreeNode; i++) {
			if (treeMatrix[node][i] != null && treeMatrix[node][i].elem() != null) {
				buildTreeString(sb, i, depth + 1, visited);
			}
		}
	}

	public static void main(String[] args) throws RootedTreeException {
		Pair<Integer, String> s = new Pair<Integer, String>(0, "papa");
		Pointer<Pair<Integer, String>> p1 = Pointer.newPointer(s);
		Pointer<Pair<Integer, String>> p2 = new Pointer<>();
		p2.point(s);

		p2.elem().setLeft(4);
		s.setLeft(1);

		System.out.println(p1.elem());
		System.out.println(p2.elem());
		System.out.println(s);
		NavigableArrayTree<Integer> tree = new NavigableArrayTree<>(10);
		tree.addRoot(0);
		tree.addChildren(tree.getCurrent(), 1);
		tree.addChildren(tree.getCurrent(), 2);
		tree.addChildren(tree.getCurrent(), 3);
		
	}
}