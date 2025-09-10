package utils.simpleStructures;

public class Pair<L, R> {
    private L left;
    private R right;

    public Pair(L leftElem, R rightElem) {
        left = leftElem;
        right = rightElem;
    }

    public L getLeft() {
        return left;
    }

    public L setLeft(L left) {
        L aux = this.left;
        this.left = left;
        return aux;
    }

    public R getRight() {
        return right;
    }

    public R setRight(R right) {
        R aux = this.right;
        this.right = right;
        return aux;
    }

	public static <L, R> Pair<L, R> of(L left, R right) {
		return new Pair<L,R>(left, right);
	}

    @Override
    public String toString() {
        return "< " + left + " , " + right + " >";
    }

    // @Override
    // public int hashCode() {
    //     return toString().hashCode();
    // }

    @Override
    @SuppressWarnings("unchecked")
    public boolean equals(Object obj) {
        boolean res = obj instanceof Pair;
        if (res) {
            Pair<L, R> p = Pair.class.cast(obj);
            res = p.getLeft().equals(this.getLeft()) && p.getRight().equals(this.getRight());
        }
        return res;
    }
}
