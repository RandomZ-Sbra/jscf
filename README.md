## Just a Simple Compiling Framework / Java Simple Compiling Framework

Just a simple library that contains some tools to make a processor (and in a near future a full compiler) with some personalized data structures. 

## About
This is a library that I created in order to make an LR processor. It is not meant to be fast or optimal but just a tool to make things more visual and interactive in code. Having to create a processor in C from scratch made me fill sick. I tried java but the available tools that were given to us at uni didn't convince me, so I did what any reasonable person would and created my own library.

### Analyzers
Overall it was NOT meant to be OOP and that made me create this simple library that can be edited, reworked and used for fun projects to create processors with a lexic processor using `graphs`; a syntax processor using a `parser` (for now only slr, lr0 and ll1 are available, those folders create a table of symbols, I'll add a code generator for ll parsers with no table in a "not-so-near" future, or you can feel free to create one of your own!!!); the semantic is more tricky... I did a bunch of spaghetti code for the "`semantic processor`" that works using an xml file or code in java with a `Class` and `annotations` as the main resource to operate. I'll explain it later and add some examples in near commits (I just need to know what am I legally allowed to publish from my original work and transfer it to the library as examples of use).

However, if you wish to try and see what the semantic processor does or how the utility class `Grammars` work welp... I'm so sorry for what you'll have to endure, hope you enjoy challenges. I have some java doc that I'll be updating sooner or later. The main issue is that some parts are only in spanish while others are fully in english. I do have a plan to join both docs but for now I can only wish you good luck with that. 

### Semantic
Well, this is an awkward package... The thing is that it has to be able to process an xml file given by the user where it takes the grammar and the set of rules (coded by the user) and translate it as a processor. It creates a bunch of `Methods` that will be called by their name in an static class compiled in runtime (yes... I did a full compilation of a class in runtime). But also uses the `Class` given with the `annotations` to add those methods to the map. It also has a way to inject args, when an arg is called with the name "arg{NUM}" it will be injected directly from an array of args given in the method "`callRuleSemanticActions`". So for example if a method is called in the set of rules through the xml file with the args="arg3", the method will look into the given array of objects and insert the index 3 of such array each time (don't worry, I'll make it easier to use in a near future, for now I can only give the xsd schema and a example of the rules in the xml file; the rules that aren't defined in the xml were defined in another class with the annotation `@SemAction`).

Ah yeah, and the annotation processing is yet to be done, so ignore those classes, you only need "`@SemAction`" or "`@SemDefinition`" as the processing is done in runtime with the class `SemProcessor` (gotta fix that) :\)

### Grammars
`Grammars` is a utility class used to parse a grammar from a file in [BNF](https://en.wikipedia.org/wiki/Backus–Naur_form) notation. Beware that every symbol is considered as "terminal" unless there's a rule that contains such symbol at the left of the production. The arrow that separates the non terminal from its production is "->". The lambda term is expressed as a final static field in the class `Production` and is `public static final String EMPTY = "lambda";`. So if you wish to add a "lambda" term you only have to write it exactly as the field specifies. You can change that field to any other string, but do it ONLY for that field, the rest of the library depends on it as I always use "`Production.EMPTY`" to refer to a lambda production.

#### Example Grammar for "Grammars"
```
S' -> Program
Program -> DeclList
DeclList -> DeclList Decl
DeclList -> ''
Decl -> VarDecl
Decl -> FuncDecl
VarDecl -> Type id ;
FuncDecl -> function Type id ( Args )
FuncDecl -> function Type id ( )
Args -> Type id , Args
Args -> Type id
Type -> int
Type -> str
Type -> void
```

Grammars also contains utilities to get the closured grammar and the set of first and follow. You can also create a grammar and its productions with the constructor of `Grammar`. A `Production` will be generated from any grammar. A `Production` is an `Automaton` or directed graph with some actions reserved to the rules of the grammar. Each node is named after the left production of the rule and the returned key is the set of right productions as a String with the number of the rule at the right. Each node is connected to the other non-terminal productions that are contained within their own productions. So if S -> a B and "B" is a non-terminal, the graph will contain the Node "S" which has {"a B", 0} as the HashMap to return as Elem, then the node "S" will be connected to the node "B" and can be traversed normally. You should check the "graph" folder (yes... It's also spaghetti code, but I'm writing the docs and it's simple once you get used to it). Every graph has a "regular" way to traverse it following the rules and connections and a "privileged" way to traverse it just setting the pointer to the node you want. Regular automatons don't have "names" only numbers as nodes, you´ll need a "`HeapAutomaton`" in order to be able to set "labels" to each node as the automatons are stored in Arrays which are in the class "`NavigableArrayGraph`". 

Oh, also some code is not fully mine, specifically the "`TableGenerator`" class... I can't find the original author so if you are the author or you know him welp, feel free to open an issue and I'll name him. I did modify some things from the original but I still feel bad for not being able to give the author the proper credits. 