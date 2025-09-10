package utils.simpleStructures;

import java.util.ArrayList;
import java.awt.Color;

public class Token<E, K> extends Pair<E, K>{
    private Color color;
	private String additionalInfo;

    public Token(E elem, K key) {
        super(elem, key);
        color = null;
    }

    public Token(E elem, K key, Color c) {
        super(elem, key);
        color = c;
    }

	public Token(E elem, K key, String additionalInfo) {
        super(elem, key);
        color = null;
		this.additionalInfo = additionalInfo;
    }

    public Token(E elem, K key, Color c, String additionalInfo) {
        super(elem, key);
        color = c;
		this.additionalInfo = additionalInfo;
    }

    public static <L, R> Token<L, R> copyToken(Token<L, R> token) {
        Token<L, R> res = new Token<L,R>(token.getLeft(), token.getRight());
		res.color = token.color;
		res.additionalInfo = token.additionalInfo;
		return res;
    }

    @SuppressWarnings("unchecked")
    public static <R, L> Token<L, R>[] tokenArray(L[] left, R[] right) {
        if (left.length != right.length) {
            return null;
        }
        ArrayList<Token<L, R>> res = new ArrayList<>();
        for (int i = 0; i < right.length; i++) {
            res.add(new Token<>(left[i], right[i]));
        }
        return res.toArray(new Token[left.length]);
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }

	public void setAdditionalInfo(String additionalInfo) {
		this.additionalInfo = additionalInfo;
	}

	public String getAdditionalInfo() {
		return additionalInfo;
	}

	@Override
	public String toString() {
		return additionalInfo == null? super.toString() : super.toString() + "\t////" + additionalInfo;
	}
}
