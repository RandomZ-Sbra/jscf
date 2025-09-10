package utils.tree;

import utils.simpleStructures.TrieNode;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

public class Trie<E> {

    private TrieNode<E> root;

    public Trie() {
        root = new TrieNode<>();
    }

	public Trie(TrieNode<E> root) {
		
	}

    public Trie(E[] elems) {
        root = new TrieNode<>();
        insert(elems);
    }
    public Trie(E[][] elems) {
        root = new TrieNode<>();
        for (int i = 0; i < elems.length; i++) {
            insert(elems[i]);
        }
    }

    public void insert(E[] elems) {
        HashMap<E, TrieNode<E>> children = root.getChildren();
        for(int i = 0; i < elems.length; i++) {
            E aux = elems[i];
            TrieNode<E> node;
            if(children.containsKey(aux)) {
                node = children.get(aux);
            } else { 
                node = new TrieNode<>(aux);
                children.put(aux, node);
            }
            children = node.getChildren();

            if(i == elems.length - 1) {
                node.setLeaf(true);
            }
        }
    }

    public boolean search(E[] elems) {
        HashMap<E, TrieNode<E>> children = root.getChildren();

        TrieNode<E> node = null;
        for(int i = 0; i < elems.length; i++) {
            E aux = elems[i];
            if(children.containsKey(aux)) {
                node = children.get(aux);
                children = node.getChildren();
            } else { 
                node = null;
                break;
            }
        }

        if(node != null && node.isLeaf()) {
            return true;
        } else {
            return false;
        }
    }

    public TrieNode<E> searchNode(E[] elems) {
        TrieNode<E> current = root;
        for (int i = 0; i < elems.length; i++) {
            if (!current.getChildren().containsKey(elems[i])) {
                current = null;
                break;
            }
            current = current.getChildren().get(elems[i]);
        }
        return current;
    }

    public List<List<E>> getAllWords() {
        LinkedList<List<E>> res = new LinkedList<>();
        var it = root.getChildren().values().iterator();
        while (it.hasNext()) {
            recursiveTraversal(it.next(), res, new LinkedList<>());
        }
        return res;
    }

    public TrieNode<E> getRoot() {
        return root;
    }

    private void recursiveTraversal(TrieNode<E> node, LinkedList<List<E>> toAdd, List<E> current) {
        current.add(node.getElem());
        if (!current.isEmpty() && node.isLeaf()) {
            toAdd.add(new LinkedList<>(current));
        }
        var it = node.getChildren().values().iterator();
        while (it.hasNext()) {
            recursiveTraversal(it.next(), toAdd, current);
        }
        if (!current.isEmpty())
            current.remove(current.size()-1);
        return;
    }

    @Override
    public String toString() {
        return traversePreOrder(root, new ArrayList<>(root.getChildren().values()), 0);
    }

    private String traversePreOrder(TrieNode<E> root, List<TrieNode<E>> toTraverse, int pos) {
        if (root == null) {
            return "";
        }
    
        StringBuilder sb = new StringBuilder();
        sb.append(root+"\n");
        String connection;
        while ( pos < toTraverse.size()) {
            connection = (pos < toTraverse.size()-1) ? "├──" : "└──";
            traverseNodes(sb, toTraverse.get(pos), "", connection, 0, new ArrayList<>(toTraverse.get(pos).getChildren().values()), pos < toTraverse.size()-1);    
            pos++;
        }
        return sb.toString();
    }

    private void traverseNodes(StringBuilder sb, TrieNode<E> parent, String padding, String pointer, int index, List<TrieNode<E>> children, boolean hasSiblings) {
        sb.append(padding);
        sb.append(pointer);
        sb.append(parent);
        sb.append("\n");
        StringBuilder paddingBuilder = new StringBuilder(padding);
        if (hasSiblings) {
            paddingBuilder.append("│  ");
        } else {
            paddingBuilder.append("   ");
        }
        String paddingForBoth = paddingBuilder.toString() + "   ";
        String connection;
        if (index < children.size())
            while (index < children.size()) {
                hasSiblings = index < children.size()-1;
                connection = (hasSiblings) ? "├──" : "└──";
                traverseNodes(sb, children.get(index), paddingForBoth, connection, 0, new ArrayList<>(children.get(index).getChildren().values()), hasSiblings);
                index++;
            }
        return;
    }

    public static Trie<String> parseFile(File f) {
        if (!f.exists() || !f.isFile())
            throw new RuntimeException("Attempted to parse file to trie, but couldn't be found.");
            Trie<String> res = new Trie<>();
        try {
            BufferedReader rd = new BufferedReader(new FileReader(f));
            String s;
            while ((s = rd.readLine()) != null) {
                if (!s.isEmpty() && !s.isBlank()) {
                    res.insert(s.split(" "));
                }
            }
            rd.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return res;
    }

    public static Trie<Character> parseFile(File f, Charset cod) {
        if (!f.exists() || !f.isFile())
            throw new RuntimeException("Attempted to parse file to trie, but couldn't be found.");
            Trie<Character> res = new Trie<>();
        try {
            InputStreamReader rd = new InputStreamReader(new FileInputStream(f), cod);
            int read;
            Character c;
            Stack<Character> chain = new Stack<>();
            while ((read = rd.read()) != -1) {
                c = Character.toChars(read)[0];
                if (Character.isWhitespace(c)) {
                    res.insert(chain.toArray(new Character[chain.size()]));
                    chain.removeAll(chain);
                } else {
                    chain.add(c);
                }
            }
            if (!chain.isEmpty())
                res.insert(chain.toArray(new Character[chain.size()]));
            rd.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return res;
    }

	public static void main(String[] args) {
		Trie<String> t = new Trie<>();
		t.insert(new String[]{"b", "b", "c"});
		t.insert(new String[]{"a", "d"});
		t.insert(new String[]{"c", "c", "c"});
		t.insert(new String[]{"b", "a", "c"});
		System.out.println(t.toString());
		System.out.println(t.search(new String[]{"a", "b", "c"}));
		Trie<Integer> t2 = new Trie<>(new Integer[][]{{0, 1, 2}, {0, 2, 2}, {2, 4}, {3, 5, 5}, {3, 4}, {3, 4, 3}});
		System.out.println(t2);
	}
}
