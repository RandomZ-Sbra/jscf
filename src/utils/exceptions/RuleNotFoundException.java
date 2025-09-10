package utils.exceptions;

public class RuleNotFoundException extends RuntimeException {
	public RuleNotFoundException(String rule) {
		super("The rule \"" + rule + "\" is not currently present in the specified grammar.");
	}
}
