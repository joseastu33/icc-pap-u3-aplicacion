import java.awt.Color;

public class FondoDiscoDecorador extends FondoDecorador{
    private volatile Color color = Color.WHITE;
    private volatile boolean activo = false;
    private Thread hilo;

    private final Color[] colores = {
        Color.RED,
        Color.BLUE,
        Color.MAGENTA,
        Color.YELLOW,
        Color.CYAN,
        Color.ORANGE
    };

    public FondoDiscoDecorador(Fondo base) {
        super(base);
    }
    public synchronized void activar(){
        if(activo){
            return;
        }
        activo = true;
        hilo = new Thread(() -> {
            int indice = 0;
            while(activo){
                color = colores[indice];
                indice = (indice + 1)%colores.length;
                try {
                    Thread.sleep(400);
                } catch (InterruptedException e){
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        //daemon: hace que un HILO sea uno de SEGUNDO PLANO
        //NO son los que mantienen viva a la APLICACION
        hilo.setDaemon(activo);
        hilo.start();
    }
    public synchronized void detener(){
        activo = false;
        if(hilo != null){
            hilo.interrupt();
            hilo = null;
        }
        color = base.obtenerColor();
    }
    @Override
    public Color obtenerColor(){
        return activo ? color : base.obtenerColor();
    }
    
}
