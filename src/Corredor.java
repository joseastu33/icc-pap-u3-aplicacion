import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;
public class Corredor {
    final String nombre;
    final Color color;
    int x;

    public Corredor(String nombre, int x, Color color){
        this.nombre = nombre;
        this.color = color;
        this.x = x;
    }

    public int paso(){
        return ThreadLocalRandom.current().nextInt(3,12); //el calculo se realiza en cada HILO : YA NO en el MAIN
        //ahora va a tomar el HILO CORREDOR
    }

    public int pausa(){
        return ThreadLocalRandom.current().nextInt(60,160); //el calculo se realiza en cada HILO : YA NO en el MAIN
    }
    //en lugar de implementar la interfaz clonable
    //creo MI PROPIO METODO DE COPIA
    //el metodo copiar termina siendo el PATRON PROTOTYPE
    //para clonar el corredor con un metodo explicito
    //explícito porque DESARROLLE MI PROPIO metodo sin
    //sin implementar la INTERFAZ Clonable
    public Corredor copiar(String name){
        return new Corredor(name, this.x, this.color);
    }

}
