package utils.parser;

public class Accion {
    private AccionTipo tipo;
    private int operando;

    public Accion(AccionTipo tipo, int operando){
        this.tipo = tipo;
        this.operando = operando;
    }

    public AccionTipo geTipo(){
        return this.tipo;
    }

    public int getOperando() {
        return this.operando;
    }

    @Override
    public String toString(){
        return tipo + " " + (tipo == AccionTipo.ACCEPT? "":operando);
    }
    
}
