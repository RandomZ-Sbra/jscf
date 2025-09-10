package utils.tree;

import java.io.PrintStream;
import java.util.Arrays;

import utils.simpleStructures.Pair;

public class BinaryArrayTree<E> {

    // Member variables of this class
    public static final int rootIndex = 0;
    private Pair<E, Boolean>[] arr;

    @SuppressWarnings("unchecked")
    public BinaryArrayTree() {
        arr = new Pair[10];
    }

    // Method 1
    // Creating root node
    public void Root(E key) {
        arr[0] = new Pair<E, Boolean>(key, false);
    }

    // Method 2
    // Creating left son of root
    public void set_Left(E key, boolean isWord, int parent) {
        int t = (parent * 2) + 1;

        if (arr[parent] == null || arr[parent].getRight() == null) {
            System.out.printf(
                    "Can't set child at %d, no parent found\n",
                    t);
        } else {
            if (arr.length <= t) {
                Arrays.copyOf(arr, arr.length * 2);
            }
            if (arr[t] == null)
                arr[t] = new Pair<E, Boolean>(key, isWord);
            else {
                arr[t].setLeft(key);
                arr[t].setRight(isWord);
            }
        }
    }

    // Method 3
    // Creating right son of root
    public void set_Right(E key, boolean isWord, int parent) {
        int t = (parent * 2) + 2;

        if (arr[parent] == null || arr[parent].getRight() == null) {
            System.out.printf(
                    "Can't set child at %d, no parent found\n",
                    t);
        } else {
            if (arr.length <= t) {
                Arrays.copyOf(arr, arr.length * 2);
            }
            if (arr[t] == null)
                arr[t] = new Pair<E, Boolean>(key, isWord);
            else {
                arr[t].setLeft(key);
                arr[t].setRight(isWord);
            }
        }
    }

    public Pair<E, Boolean> getRoot() {
        return arr[0];
    }

    public static int getLeftIndex(int parentIndex) {
        return parentIndex * 2 + 1;
    }

    public static int getRightIndex(int parentIndex) {
        return parentIndex * 2 + 2;
    }

    public Pair<E, Boolean> getLeft(int index) {
        if ((index * 2 + 1) < arr.length)
            return arr[index * 2 + 1];
        else
            return null;
    }

    public Pair<E, Boolean> getRight(int index) {
        if ((index * 2 + 2) < arr.length)
            return arr[index * 2 + 2];
        else
            return null;
    }

    public int getParentIndex(int childIndex) {
        if (childIndex == 0 || childIndex >= arr.length || arr[childIndex] == null)
            return 0;
        if (childIndex % 2 == 0)
            return (childIndex - 2) / 2;
        else
            return (childIndex - 1) / 2;
    }

    // Method 4
    // To print our tree
    public void print_Tree() {

        // Iterating using for loop
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] != null)
                System.out.print(arr[i]);
            else
                System.out.print("-");
            /*
             * a
             * / \
             * b c
             * / \ / \
             * d e f g
             */
        }
    }


    private String traversePreOrder(int root) {

        if (arr[root] == null) {
            return "";
        }
    
        StringBuilder sb = new StringBuilder();
        sb.append(arr[root]+"\n");
    
        String pointerRight = "└──";
        String pointerLeft = (this.getRight(root) != null) ? "├──" : "└──";
    
        traverseNodes(sb, "", pointerLeft, getLeftIndex(root), this.getRight(root) != null);
        traverseNodes(sb, "", pointerRight, getRightIndex(root), false);
    
        return sb.toString();
    }

    private void traverseNodes(StringBuilder sb, String padding, String pointer, int index, boolean hasRightSibling) {
        if (index < arr.length && arr[index] != null) {
            sb.append(padding);
            sb.append(pointer);
            sb.append(arr[index]);
            sb.append("\n");
            StringBuilder paddingBuilder = new StringBuilder(padding);
            if (hasRightSibling) {
                paddingBuilder.append("│  ");
            } else {
                paddingBuilder.append("   ");
            }
            String paddingForBoth = paddingBuilder.toString();
            String pointerRight = "└──";
            String pointerLeft = (this.getRight(index) != null) ? "├──" : "└──";

            traverseNodes(sb, paddingForBoth, pointerLeft, getLeftIndex(index), this.getRight(index) != null);
            traverseNodes(sb, paddingForBoth, pointerRight, getRightIndex(index), false);
        }
    }

    public void printTree(PrintStream os) {
        os.print("\n" + traversePreOrder(rootIndex));
    }
}
