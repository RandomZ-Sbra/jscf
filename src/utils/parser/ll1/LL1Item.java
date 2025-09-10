package utils.parser.ll1;

import java.util.List;

import utils.simpleStructures.Pair;

public class LL1Item {
	private int ruleIndex;
	private Pair<String, List<String>> rule;

	public LL1Item(int index, Pair<String, List<String>> rule) {
		this.ruleIndex = index;
		this.rule = rule;
	}

	public Pair<String, List<String>> getRule() {
		return rule;
	}

	public int getRuleIndex() {
		return ruleIndex;
	}
}
