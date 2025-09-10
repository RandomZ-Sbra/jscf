package utils.simpleStructures;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import utils.grammar.Grammar;
import utils.grammar.Grammars;

public class TreeNode<E> extends Pointer<E> {
	private TreeNode<E> parent;
	private TreeNode<E> rightSibling;
	private TreeNode<E> leftSibling;
	private TreeNode<E> leftChildren;
	private TreeNode<E> rightChildren;

	public TreeNode(E elem) {
		this.point(elem);
	}

	public TreeNode<E> addChildrenLeft(E elem) {
		TreeNode<E> children = new TreeNode<>(elem);
		if (children.equals(this)) {
			throw new IllegalArgumentException();
		}
		children.parent = this;
		children.leftSibling = null;
		children.rightSibling = this.leftChildren;
		if (this.leftChildren != null)
			this.leftChildren.leftSibling = children;
		this.rightChildren = this.rightChildren == null ? children : this.rightChildren;
		this.leftChildren = children;
		return children;
	}

	public TreeNode<E> addChildrenRight(E elem) {
		TreeNode<E> children = new TreeNode<>(elem);
		if (children.equals(this)) {
			throw new IllegalArgumentException();
		}
		children.parent = this;
		children.leftSibling = this.rightChildren;
		if (this.rightChildren != null)
			this.rightChildren.rightSibling = children;
		this.leftChildren = this.leftChildren == null ? children : this.leftChildren;
		this.rightChildren = children;
		return children;
	}

	public TreeNode<E> addRightSibling(E elem) {
		TreeNode<E> sibling = new TreeNode<>(elem);
		sibling.leftSibling = this;
		TreeNode<E> aux = this.rightSibling;
		this.rightSibling = sibling;
		sibling.rightSibling = aux;
		return sibling;
	}

	public TreeNode<E> addLeftSibling(E elem) {
		TreeNode<E> sibling = new TreeNode<>(elem);
		sibling.rightSibling = this;
		TreeNode<E> aux = this.leftSibling;
		this.leftSibling = sibling;
		sibling.leftSibling = aux;
		return sibling;
	}

	public TreeNode<E> addParent(E elem) {
		if (this.parent != null) {
			throw new IllegalArgumentException("Current node already has a parent");
		}
		TreeNode<E> parent = new TreeNode<>(elem);
		this.parent = parent;
		TreeNode<E> leftMostSibling = this;
		while (leftMostSibling.leftSibling != null /* && leftMostSibling.parent == null */) {
			leftMostSibling = leftMostSibling.leftSibling;
			leftMostSibling.parent = parent;
		}
		TreeNode<E> rightMostSibling = this;
		while (rightMostSibling.rightSibling != null /* && rightMostSibling.parent == null */) {
			rightMostSibling = rightMostSibling.rightSibling;
			rightMostSibling.parent = parent;
		}
		this.parent.leftChildren = leftMostSibling;
		this.parent.rightChildren = rightMostSibling;
		return parent;
	}

	// public void setParent(TreeNode<E> parent) {
	// this.parent = parent;
	// }

	public TreeNode<E> getParent() {
		return parent;
	}

	public void setLeftSibling(TreeNode<E> sibling) {
		sibling.rightSibling = this;
		TreeNode<E> aux = this.leftSibling;
		this.leftSibling = sibling;
		sibling.leftSibling = aux;
	}

	public TreeNode<E> getLeftSibling() {
		return leftSibling;
	}

	public void setLeftChildren(TreeNode<E> children) {
		// if (children.equals(this)) {
		// 	throw new IllegalArgumentException();
		// }
		children.parent = this;
		children.leftSibling = null;
		children.rightSibling = this.leftChildren;
		if (this.leftChildren != null)
			this.leftChildren.leftSibling = children;
		this.rightChildren = this.rightChildren == null ? children : this.rightChildren;
		this.leftChildren = children;
	}

	public TreeNode<E> getLeftChildren() {
		return leftChildren;
	}

	public TreeNode<E> getRightChildren() {
		return rightChildren;
	}

	public void setRightChildren(TreeNode<E> children) {
		// if (children.equals(this)) {
		// 	throw new IllegalArgumentException();
		// }
		this.leftChildren = this.leftChildren == null ? children : this.leftChildren;
		children.parent = this;
		children.leftSibling = this.rightChildren;
		if (this.rightChildren != null)
			this.rightChildren.rightSibling = children;
		this.rightChildren = children;
	}

	public void setRightSibling(TreeNode<E> sibling) {
		sibling.leftSibling = this;
		TreeNode<E> aux = this.rightSibling;
		this.rightSibling = sibling;
		sibling.rightSibling = aux;
	}

	public TreeNode<E> getRightSibling() {
		return rightSibling;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		TreeNode<E> root = this;
		// while (root.parent != null) {
		// 	root = root.parent;
		// }
		toStringHelper(root, sb, "", true);
		return sb.toString();
	}

	private void toStringHelper(TreeNode<E> node, StringBuilder sb, String prefix, boolean isLast) {
		if (node == null) {
			return;
		}

		sb.append(prefix)
				.append(isLast ? "└── " : "├── ")
				.append(node.elem().toString())
				.append("\n");

		String childPrefix = prefix + (isLast ? "\t" : "│\t");

		TreeNode<E> child = node.getLeftChildren();
		while (child != null) {
			boolean lastChild = (child.getRightSibling() == null);
			toStringHelper(child, sb, childPrefix, lastChild);
			child = child.getRightSibling();
		}
	}

	public static void main(String[] args) {
		TreeNode<Character> node = new TreeNode<Character>('a');
		node.addChildrenLeft('b');
		node.addChildrenLeft('a');
		node.addChildrenRight('c');
		node.getLeftChildren().getRightSibling().addChildrenRight('g');
		node.getRightChildren().addChildrenRight('f');

		// Pointer<TreeNode<Character>> p = Pointer.newPointer(node);
		// String s = "init: ";
		// while (p.elem() != null) {
		// System.out.println(s + p.elem().elem());
		// if (p.elem().rightSibling != null) {
		// s = "rSibling: ";
		// p.point(p.elem().rightSibling);
		// } else {
		// p.point(node);
		// if (p.elem().leftChildren != null) {
		// s = "lChildren: ";
		// node = p.elem().leftChildren;
		// p.point(node);
		// } else
		// p.point(null);
		// }
		// }
		System.out.println(node.toString());

		// Tipo -> string
		TreeNode<String> tree = new TreeNode<String>("string");
		tree = tree.addParent("Tipo");
		// idOp -> = id + id
		tree = tree.addRightSibling("idOp");
		tree.addChildrenRight("=");
		tree.addChildrenRight("id");
		tree.addChildrenRight("+");
		tree.addChildrenRight("id");
		// Dec -> var Tipo id idOp ;
		// split ... [<- idOp ->] [;] -> cola
		// foreach if terminal then addLeftSibling
		ArrayList<String> noTerminales = new ArrayList<>(Arrays.asList(new String[]{"Dec", "Tipo", "idOp", "Programa"}));
		String[] regla = new String[]{"declare", "var", "as", "Tipo", "id", ":", "idOp", ";", "Programa"};
		String parent = "Dec";
		// Algoritmo:
		TreeNode<String> aux = tree.addParent(parent);
		for (int i = regla.length - 1; i >= 0; i--) {
			if (tree == null) {
				aux.addChildrenLeft(regla[i]);
			} else if (noTerminales.contains(regla[i])) {
				tree = tree.getLeftSibling();
			} else {
				tree.addRightSibling(regla[i]);
			}
		}
		tree = aux;
		System.out.println(tree.toString());
		/*
		 * Dec -> var Tipo id = idOp ;
		 * idOp -> = id + id
		 */

		Map<String, TreeNode<String>> nodes = new HashMap<>(); // Guarda los nodos de los no terminales
		TreeNode<String> root = null;
		Grammar<String> g = Grammars.parseFile(new File("./gramatica_definitiva.txt"));
		String[] rules = new String[]{"Tipo -> int", //
						"Factor -> entero", //
						"Term -> Factor", //
						"Expresion -> Term", //
						"AsignacionOpt -> asignacion Expresion", //
						"Declaracion -> var Tipo identificador AsignacionOpt puntocoma", //
						"Tipo -> string", //
						"AsignacionOpt -> lambda", //
						"Declaracion -> var Tipo identificador AsignacionOpt puntocoma", //
						"Programa -> lambda", //
						"Programa -> Declaracion Programa", //
						"Programa -> Declaracion Programa"};
		for (String rule : rules) {
			String[] parts = rule.split(" -> ");
			if (parts.length != 2) continue; // Validación básica
			
			String nonTerminal = parts[0].trim();
			String[] production = parts[1].trim().split(" ");
			
			TreeNode<String> parentNode = nodes.computeIfAbsent(nonTerminal, TreeNode::new);
			if (root == null) root = parentNode; // Definir la raíz la primera vez
			
			TreeNode<String> lastChild = null;
			for (String symbol : production) {
				TreeNode<String> childNode = new TreeNode<>(symbol);
				
				if (g.isNonTerminal(symbol)) {
					nodes.putIfAbsent(symbol, childNode); // Asegurar que los no terminales sean únicos
				}
				
				if (lastChild == null) {
					parentNode.addChildrenLeft(symbol); // Agrega el primer hijo a la izquierda
				} else {
					lastChild.addRightSibling(symbol); // Agregar los hermanos derechos
				}
				lastChild = childNode;
			}
		}
		System.out.println(root.toString());
		short s = Short.MAX_VALUE;
		s++;
		System.out.println(s);
	}
}
