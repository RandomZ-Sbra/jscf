package utils.exceptions;

import utils.grammar.production.Production;

public class WrongSymbolException extends RuntimeException {
	
	public WrongSymbolException() {
		super("Detected reserved symbols in grammar.\nThe symbol \"" + Production.END + "\" is not allowed to be in terminal or non terminal productions and the symbol \"" + Production.EMPTY + "\" is not allowed to be a non terminal.");
	}

}
