package utils.semantic;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintStream;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Stack;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.logging.StreamHandler;
import java.util.regex.Pattern;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import utils.annotations.NotNull;
import utils.annotations.SemAction;
import utils.annotations.SemDefinition;
import utils.exceptions.RuleNotFoundException;
import utils.grammar.Grammar;
import utils.grammar.Grammars;
import utils.simpleStructures.Pair;

public class SemProcessor {
	private Logger log;
	private PrintStream loggerStream;
	private static String CLASS_NAME = "SemActionsDynamicClass";
	private static final String CLASS_PATH = System.getProperty("java.class.path") + File.separator;
	private String classSuffix = "";
	private Map<String, Method> semActionsTable;
	private Map<Integer, List<Pair<String, List<String>>>> semRulesTable;
	private Grammar<?> grammar;
	public static final Pattern indexPat = Pattern.compile("(.+)(_\\{)(\\d+)(\\})");

	public SemProcessor(@NotNull Grammar<?> g, Class<?> semAnalizerClass, @NotNull Path semXMLPath)
			throws NullPointerException {
		grammar = g;
		log = Logger.getGlobal();
		loggerStream = System.err;
		log.setUseParentHandlers(false);
		log.addHandler(new StreamHandler(loggerStream, new SimpleFormatter()));
		this.semActionsTable = Map.copyOf(setSemanticActions(semAnalizerClass, semXMLPath.toFile()));
		this.semRulesTable = Map.copyOf(setRuleActions(semXMLPath.toFile()));
	}

	public SemProcessor(@NotNull Grammar<?> g, @NotNull Path semXMLPath) throws NullPointerException {
		this(g, null, semXMLPath);
	}

	public SemProcessor(@NotNull Grammar<?> g, Class<?> semAnalizerClass, @NotNull Path semXMLPath, PrintStream loggerOutput, Level logLevel)
			throws NullPointerException {
		grammar = g;
		log = Logger.getLogger(this.getClass().getName());
		loggerStream = loggerOutput;
		log.setUseParentHandlers(false);
		StreamHandler h = new StreamHandler(loggerStream, new SimpleFormatter());
		h.setLevel(logLevel);
		log.addHandler(h);
		log.setLevel(logLevel);
		log.config("log config implemented");
		this.semActionsTable = Map.copyOf(setSemanticActions(semAnalizerClass, semXMLPath.toFile()));
		this.semRulesTable = Map.copyOf(setRuleActions(semXMLPath.toFile()));
	}

	public SemProcessor(@NotNull Grammar<?> g, @NotNull Path semXMLPath, PrintStream loggerOutput, Level logLevel) throws NullPointerException {
		this(g, null, semXMLPath, loggerOutput, logLevel);
	}

	public Map<String, Method> getSemActionsTable() {
		return semActionsTable;
	}

	public Object callActionByName(@NotNull String method, Object... args)
			throws IllegalAccessException, InvocationTargetException {
		if (args == null || args.length == 0)
			return semActionsTable.get(method).invoke(null);
		Method m = semActionsTable.get(method);
		Class<?>[] paramTypes = m.getParameterTypes();
		if (paramTypes.length > 0 && paramTypes[paramTypes.length - 1].isArray()) {
			int fixedArgsCount = paramTypes.length - 1;
			Object[] fixedArgs = Arrays.copyOf(args, fixedArgsCount, Object[].class);
			Class<?> varargsType = paramTypes[fixedArgsCount].getComponentType();
            Object varargsArray = Array.newInstance(varargsType, Math.max(0, args.length - fixedArgsCount));
			for (int i = fixedArgsCount, j = 0; i < args.length; i++, j++) {
                Array.set(varargsArray, j, args[i]);
            }
			Object[] finalArgs = Arrays.copyOf(fixedArgs, fixedArgs.length + 1);
			finalArgs[fixedArgs.length] = varargsArray;
			return m.invoke(null, finalArgs);
		} else {
			return m.invoke(null, args);
		}
	}

	/**
	 * Llama a las reglas semánticas guardadas para una determinada regla en el
	 * orden establecido. Este método permite inyectar argumentos de cualquier tipo
	 * en los métodos dados, para ello se debe ecribir en el fichero {@code xml} la
	 * función con el argumento "{@code argn}" siendo "n" el número del índice
	 * dentro del parámetro {@code inyectArgs}.
	 * 
	 * @param rule       número de la regla a la que se aplican las acciones
	 *                   semánticas.
	 * @param inyectArgs argumentos a inyectar en los métodos. Deben ser
	 *                   especificados en el fichero {@code xml} antes.
	 */
	public void callRuleSemanticActions(int rule, Object... inyectArgs) {
		if (!semRulesTable.containsKey(rule))
			return;
		semRulesTable.get(rule).forEach(action -> {
			List<Object> args = new LinkedList<>();
			for (int i = 0; i < action.getRight().size(); i++) {
				if (action.getRight().get(i).matches("arg\\d+")) {
					int argIndex = Integer.parseInt(action.getRight().get(i).substring(3));
					args.add(inyectArgs[argIndex]);
				} else if (!action.getRight().get(i).isEmpty())
					args.add(action.getRight().get(i));
			}
			try {
				callActionByName(action.getLeft(), args.toArray());
			} catch (IllegalAccessException | InvocationTargetException e) {
				System.err.println("Exception thrown on method \"" + action.getLeft()  + "\" with args \"" + args.toString() + '"');
				throw new RuntimeException(e);
			}
		});
	}

	private Hashtable<Integer, List<Pair<String, List<String>>>> setRuleActions(@NotNull File xmlSemActionFile) {
		try {
			Hashtable<Integer, List<Pair<String, List<String>>>> semRulesTable = new Hashtable<>();
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document document = builder.parse(xmlSemActionFile);

			document.getDocumentElement().normalize();
			Element reglasElement = (Element) document.getElementsByTagName("grammar").item(0); // TODO: typeCheck SLR o
																								// LL
			NodeList functionNodes = reglasElement.getChildNodes();
			for (int i = 0; i < functionNodes.getLength(); i++) {
				Node functionNode = functionNodes.item(i);
				if (functionNode.getNodeType() == Node.ELEMENT_NODE) {
					Element functionElement = (Element) functionNode;

					// TODO: hacer compatible con otros tipos a parte de string...
					String name = functionElement.getTagName();
					List<String> arguments = Arrays
							.asList(functionElement.getAttribute("args").trim().split("\\s*,\\s*"));
					int ruleIndex;
					try {
						ruleIndex = Integer.parseInt(functionElement.getTextContent().trim());
						semRulesTable.computeIfAbsent(ruleIndex, m -> new LinkedList<>())
								.add(new Pair<String, List<String>>(name, arguments));
					} catch (NumberFormatException e) {
						String rule = functionElement.getTextContent();
						ruleIndex = grammar.encuentraIndiceProd(rule.split("\\s*->\\s*", 2)[0].trim(),
								Arrays.asList(rule.split("\\s*->\\s*", 2)[1].trim().split("\\s+"))); //TODO: mejorar mensaje de excepción si no encuentra regla
						if (ruleIndex < 0)
							throw new RuleNotFoundException(rule);
						semRulesTable.computeIfAbsent(ruleIndex, m -> new LinkedList<>())
								.add(new Pair<String, List<String>>(name, arguments));
					}

					// String methodBody = methodElement.getTextContent();
					// String retType = methodElement.hasAttribute("returns")
					// ? methodElement.getAttribute("returns")
					// : null;

				}
			}
			return semRulesTable;
		} catch (Exception e) {
			log.severe(e.getLocalizedMessage());
			return null;
		}
	}

	private Hashtable<String, Method> setSemanticActions(Class<?> semAnalizer, File xmlSemActionFile) {
		try {
			Hashtable<String, Method> semActionsTable = new Hashtable<>();
			String classDeclare = "public class " + CLASS_NAME;
			
			StringBuilder classBuilder = new StringBuilder(classDeclare + " {\n");
			Stack<String> methodsNames = new Stack<>();
			if (semAnalizer != null) {
				for (Method method : semAnalizer.getDeclaredMethods()) {
					if (!method.isDefault() && (method.isAnnotationPresent(SemDefinition.class)
							|| method.isAnnotationPresent(SemAction.class))) {
						// TODO: añadir semaction name y method a tabla y sacar nombre de parámetros
						// para poder invocar
						if (method.canAccess(null) && Modifier.isStatic(method.getModifiers())) {
							semActionsTable.put(method.getName(), method);
						} else {
							log.warning("The method \"" + method.getName() + "\" from class \""
									+ semAnalizer.getName()
									+ "\" is not accesible nor static.\n\tSkipping this method.");
						}
					}
				}
			}
			if (xmlSemActionFile == null)
				return semActionsTable;
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document document = builder.parse(xmlSemActionFile);

			document.getDocumentElement().normalize();
			NodeList declare = document.getElementsByTagName("declare");
			if (declare == null) {
				return semActionsTable;
			}
			// for (int i = 0; i < declare.getLength(); i++) {
			// //TODO...
			// }
			NodeList imports = document.getElementsByTagName("import");
			NodeList globalVars = document.getElementsByTagName("var");
			NodeList functionNodes = document.getElementsByTagName("function"); //FIXME: solo una función válida por etiqueta
			NodeList extend = document.getElementsByTagName("extends");
			if (extend.getLength() > 0) {
				Node extendsNode = extend.item(0);
				if (extendsNode.getNodeType() == Node.ELEMENT_NODE) {
					Element extendClass = (Element) extendsNode;
					classBuilder.insert(classDeclare.length(), " extends " + extendClass.getTextContent());
				}
			}
			for (int i = 0; i < imports.getLength(); i++) {
				Node importNode = imports.item(i);
				if (importNode.getNodeType() == Node.ELEMENT_NODE) {
					Element packageImport = (Element) importNode;
					classBuilder.insert(0, packageImport.getTagName() + " " + packageImport.getTextContent() + ";\n");
				}
			}
			int aux = classBuilder.length() - 3;
			for (int i = 0; i < globalVars.getLength(); i++) {
				Node varNode = globalVars.item(i);
				if (varNode.getNodeType() == Node.ELEMENT_NODE) {
					Element varElem = (Element) varNode;
					String type = varElem.hasAttribute("type")
							? varElem.getAttribute("type").replaceAll("\\¿\\¿", "<").replaceAll("\\?\\?", ">").trim()
							: "Object";
					String modifier = varElem.hasAttribute("modifier") ? varElem.getAttribute("modifier").trim()
							: "public";
					String varName = varElem.getAttribute("name");
					String value = varElem.getTextContent().replaceAll("\\¿\\¿", "<").replaceAll("\\?\\?", ">");
					classBuilder.append("\t");
					classBuilder.append(modifier);
					classBuilder.append(" static ");
					classBuilder.append(type);
					classBuilder.append(" ");
					classBuilder.append(varName);
					if (value != null && !value.isBlank()) {
						classBuilder.append(" = ");
						classBuilder.append(value);
					}
					classBuilder.append(";\n");
				}
			}
			classBuilder.append("\n");
			for (int i = 0; i < functionNodes.getLength(); i++) {
				Node functionNode = functionNodes.item(i);
				if (functionNode.getNodeType() == Node.ELEMENT_NODE) {
					Element functionElement = (Element) functionNode;
					NodeList methodNodes = functionElement.getChildNodes();
					for (int j = 0; j < methodNodes.getLength(); j++) {
						Node methodNode = methodNodes.item(j);
						if (methodNode.getNodeType() == Node.ELEMENT_NODE) {
							Element methodElement = (Element) methodNode;
							String methodName = methodElement.getTagName();
							if (methodsNames.contains(methodName))
								throw new RuntimeException(
										"[ERROR] - Duplicated method names (" + methodName
												+ ") are not allowed for semantic actions...");
							methodsNames.push(methodName);
							String arguments = methodElement.getAttribute("args").replaceAll("\\¿\\¿", "<")
									.replaceAll("\\?\\?", ">").trim();
							String methodBody = methodElement.getTextContent().replaceAll("\\¿\\¿", "<")
									.replaceAll("\\?\\?", ">");
							String retType = methodElement.hasAttribute("returns")
									? methodElement.getAttribute("returns").replaceAll("\\¿\\¿", "<")
											.replaceAll("\\?\\?", ">").trim()
									: null;

							classBuilder.append(addMethodCode(methodName, arguments, methodBody, retType));
							break;
						}
					}
				}
			}
			classBuilder.append("}");
			File javaFile = new File(CLASS_PATH + CLASS_NAME + ".java");
			long suffix = 0;
			while (javaFile.exists()) {
				javaFile = new File(CLASS_PATH + CLASS_NAME + ++suffix + ".java");
			}
			if (suffix > 0)
				classBuilder.insert(aux, suffix);
			javaFile.createNewFile();
			javaFile.deleteOnExit();
			classSuffix = suffix > 0 ? Long.toString(suffix) : "";
			// classBuilder.insert(classBuilder.indexOf(CLASS_NAME) + CLASS_NAME.length(),
			// javaFile.getName().substring(javaFile.getName().indexOf(CLASS_NAME) +
			// CLASS_NAME.length(), javaFile.getName().length() - ".java".length()));
			String fullMethodCode = classBuilder.toString();
			try (FileWriter writer = new FileWriter(javaFile)) {
				writer.write(fullMethodCode);
			}

			JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
			int compilationResult = compiler.run(null, null, loggerStream, javaFile.getPath());
			if (compilationResult == 0) {
				log.fine("Compilation successful for class: \n" + classBuilder.toString());
			} else {
				log.severe("Compilation failed for class: \n" + classBuilder.toString());
				return null;
			}
			URLClassLoader classLoader = URLClassLoader
					.newInstance(new URL[] { new File(CLASS_PATH).toURI().toURL() });
			Class<?> loadedClass = Class.forName(CLASS_NAME + classSuffix, true, classLoader);
			for (Method method : loadedClass.getDeclaredMethods()) {
				if (!method.isDefault())
					semActionsTable.put(method.getName(), method);
			}
			return semActionsTable;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public String showMethodStack() {
		StringBuilder sb = new StringBuilder("Methods in the stack:\n");
		for (Method method : semActionsTable.values()) {
			sb.append(method.getName() + "(");
			for (int i = 0; i < method.getParameters().length; i++) {
				Parameter p = method.getParameters()[i];
				if (i < method.getParameters().length - 1)
					sb.append(p.getType().getName() + " " + p.getName() + ", ");
				else
					sb.append(p.getType().getName() + " " + p.getName() + ")\n");
			}
		}
		return sb.toString();
	}

	private static String addMethodCode(String methodName, String arguments, String methodBody, String returnType) {

		return "\n\tpublic static " + Optional.ofNullable(returnType).orElse("void") + " " + methodName + "("
				+ arguments + ") {\n" +
				methodBody + "\n" +
				"\t}\n";
	}

	public void setLogLevel(Level level) {
		log.setLevel(level);
	}

	public static void main(String[] args) throws Exception {
		Grammar<String> g = Grammars.parseFile(new File("./gramatica_definitiva.txt"));
		// //System.out.println(g.toString());
		// System.out.println(g.encuentraIndiceProd("Cuerpo", Arrays.asList(new
		// String[]{"identificador", "asignacion", "Expresion", "puntocoma",
		// "Cuerpo"})));
		// var prod = g.getProduction();
		// System.out.println(prod.getElem(prod.indexOf("Cuerpo")).get(Arrays.asList(new
		// String[]{"identificador", "asignacion", "Expresion", "puntocoma",
		// "Cuerpo"})));
		// System.out.println("--------------------------");
		// System.out.println(g.encuentraIndiceProd("Programa", Arrays.asList(new
		// String[]{"Declaracion", "Programa"})));
		// System.out.println(prod.getElem(prod.indexOf("Tipo")).get(Arrays.asList(new
		// String[]{"int"})));
		// System.out.println();

		System.out.println('"' + "Tipo -> Clase string".split("\\s*->\\s*", 2)[0].trim() + '"');
		Arrays.asList("Tipo->Clase string -> a  ".split("\\s*->\\s*", 2)[1].trim().split("\\s+"))
				.forEach(e -> System.out.println('"' + e + '"'));
		SemProcessor sp = new SemProcessor(g, null, Path.of("./gramatica_semantic.xml"), System.err, Level.ALL);
		// Integer[] i = new Integer[]{1};
		// sp.semActionsTable.get("test").invoke(null, Arrays.stream(i).toArray());
		System.err.println(sp.showMethodStack());
		// sp.callActionByName("test", 0, 1, 2);
		// sp.callActionByName("holaMundo", new Object[]{});
	}
}
