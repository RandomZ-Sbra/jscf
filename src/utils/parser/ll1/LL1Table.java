package utils.parser.ll1;

import java.util.Hashtable;
import java.util.List;
import java.util.Map;

public class LL1Table extends Hashtable<String, Map<String, List<LL1Item>>> {

	public LL1Table() {
		super(150, 1.00f);
	}

	public LL1Table(int size) {
		super(size, 0.35f);
	}
}
