import java.awt.Color;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Pista {
    public static final int LADO = 28;
    private final int meta;
    private final List<Corredor> corredores;
    private String ganador;
    private boolean iniciada;
    private int secuencia;
    private Set<HiloCorredor> setCorredores;
    private boolean primary;
    private long generacionHilos = 0;
    
    public Pista(int meta){
        this.meta = meta;
        corredores = new ArrayList<>();
    }

    public synchronized void agregar(Corredor c){
        if(iniciada){ //no puedo AGREGAR si la CARRERA ya comenzo
            throw new IllegalStateException("Carrera iniciada");
        }
        corredores.add(c);
    }
    public synchronized void iniciar(){
        if(iniciada){
            return;
        }
        iniciada = true;
        setCorredores = new HashSet<>(); //los HILOS NO se van a REPETIR
        for(Corredor c : corredores){
            HiloCorredor hilo = new HiloCorredor(this, c, generacionHilos);
            setCorredores.add(hilo);
            hilo.start();
        }
    
        return;
        //al reiniciar de nuevo 
        //bandera, si estuvo en rojo inicio en azul
        //si estuvo en verde inicio en amarillo
    }
    public synchronized boolean avanzar(Corredor c, long version){
        if(version != generacionHilos || ganador != null){
            return false;
        }
        
        c.x = Math.min(meta-LADO, c.x + c.paso()); //100-28 , c.paso da un NUMERO ALEATORIO
        if(c.x + LADO >= meta){
            ganador = c.nombre;
        }
        return ganador == null; //falso
    }
    
    //la pista usa varios hilos, por eso es el PAUSA
    public synchronized long pausa(Corredor c){
        return c.pausa();
    }

    public record Estado(String nombre, int x, Color color){

    }

    public record Vista(List<Estado> corredores, String ganador){

    }

    public synchronized Vista vista(){
        return new Vista(corredores.stream() //stream es un for
        //stream: recorro, .map: hago algo por cada item de corredores
        .map(c -> new Estado(c.nombre, c.x, c.color))
        .toList(), ganador);
    }

    public int meta(){
        return meta;
    }
    public synchronized void clonar(String nombre){
        if(!iniciada || ganador != null){
            return;
        }
        for(Corredor c : corredores){
            if(c.nombre.equals(nombre)){
                //clonado LA INSTANCIA de CORREDOR
                Corredor clone = c.copiar(nombre + " - " +  (++secuencia));
                corredores.add(clone);
                //con el clone dentro del for CLONO MIENTRAS ESTOY EN EL BUCLE y no puedo hacer eso
                //nuevo hilo con la info del corredor clonado
                HiloCorredor hilo = new HiloCorredor(this, clone, generacionHilos);
                setCorredores.add(hilo);
                hilo.start();
                return;
            }
        }

    }

    public void reiniciar() {
        generacionHilos++;
        ganador = null;
        iniciada = false;
        secuencia = 0;
        primary =! primary;
        corredores.clear();
        for(HiloCorredor proceso : setCorredores){

            proceso.interrupt();
        }
        setCorredores.clear();
        corredores.add(new Corredor("A", 0, primary? Color.BLUE : Color.RED));
        corredores.add(new Corredor("B", 0, primary? Color.GREEN : Color.YELLOW));
        iniciar();
    }

    public synchronized void acelerar(String nombre){
        for(Corredor corredor : corredores){
            corredor.acelerar(ganador == null && corredor.nombre.equals(nombre));
        }
        
    }
}
