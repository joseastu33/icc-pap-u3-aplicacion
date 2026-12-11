import java.awt.Color;

public abstract class FondoDecorador implements Fondo { //deocrador ABSTRACTO
    //declara los METODOS que debe OFRECER UN DECORADOR CONCRETO
    //junto ocn el CONSTRUCTOR
    protected final Fondo base;
    public FondoDecorador(Fondo base){
        this.base = base;
    }
    @Override
    public Color obtenerColor(){
        return base.obtenerColor();
    }
}
