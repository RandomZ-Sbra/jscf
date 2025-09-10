package utils.annotations.processor;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.*;
import javax.lang.model.type.TypeKind;
import javax.tools.Diagnostic;

import utils.annotations.NotNull;

import java.util.Set;

@SupportedAnnotationTypes("NotNull")
@SupportedSourceVersion(SourceVersion.RELEASE_17)  // Cambia según tu versión de Java
public class NotNullProcessor extends AbstractProcessor {

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        for (Element element : roundEnv.getElementsAnnotatedWith(NotNull.class)) {
            if (element.getKind() == ElementKind.PARAMETER) {
                VariableElement parameter = (VariableElement) element;
                // Emitir un error si el tipo del parámetro es anulable
                if (parameter.asType().getKind() == TypeKind.NULL) {
                    processingEnv.getMessager().printMessage(
                        Diagnostic.Kind.ERROR,
                        "El parámetro '" + parameter.getSimpleName() + "' no puede ser null",
                        element
                    );
                }
            }
        }
        return true;
    }
}
