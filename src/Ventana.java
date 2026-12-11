import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import javax.swing.Timer;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;

public class Ventana extends JFrame{
    private final Pista pista;
    private final JPanel lienzo;

    private final JLabel estado;
    private static final int IZQ = 65;
    private static  final int ALTO = 55;
    private Point mouse;
    private float progresoTransformacion = 0f;
    private float objetivoTransformacion = 0f;
    private Timer timerTransformacion;
    private final FondoDiscoDecorador fondo = new FondoDiscoDecorador(new FondoNormal());
    private boolean discoActivo = false;
    private boolean efectoFantasma = false;


    public Ventana(Pista pista){
        super("Carrera de Hilos");
        this.pista= pista;
        estado = new JLabel();
        lienzo = new JPanel(){
            @Override
            protected void paintComponent(Graphics g){
                super.paintComponent(g);
                g.setColor(fondo.obtenerColor());
                g.fillRect(0, 0, getWidth(), getHeight());
                dibujar(g, pista.vista());
            }
        };
        timerTransformacion = new Timer(30, e -> {
            if(progresoTransformacion < objetivoTransformacion){
                progresoTransformacion += 0.015f;
                if(progresoTransformacion >= objetivoTransformacion){
                    progresoTransformacion = objetivoTransformacion;
                    timerTransformacion.stop();
                }
            } else if(progresoTransformacion >  objetivoTransformacion){
                progresoTransformacion -= 0.015f;
                if(progresoTransformacion <= objetivoTransformacion){
                    progresoTransformacion = objetivoTransformacion;
                    timerTransformacion.stop();
                }
            }
            lienzo.repaint();
        });
        //lienzo.setBackground(Color.WHITE);
        lienzo.setPreferredSize(new Dimension(IZQ+pista.meta()+65, 300));
        lienzo.addMouseMotionListener(new MouseMotionAdapter() {
            
            @Override
            public void mouseMoved(MouseEvent e){
                mouse = e.getPoint();
            }
        });
        lienzo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e){
                mouse = null;
                pista.acelerar((null));
            }
        });
        add(new JScrollPane(lienzo), BorderLayout.CENTER);
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnTransformarTriangulo = new JButton("Triangulos");
        btnTransformarTriangulo.addActionListener(e -> {
           objetivoTransformacion = 1f;
           if(!timerTransformacion.isRunning()){
            timerTransformacion.start();
           }
        });
        controles.add(btnTransformarTriangulo);
        JButton btnVolverCuadrados = new JButton("Vuelta Cuadrados");
        btnVolverCuadrados.addActionListener(e -> {
            objetivoTransformacion = 0f;
            if(!timerTransformacion.isRunning()){
                timerTransformacion.start();
            }
        });
        controles.add(btnVolverCuadrados);
        JButton btnDisco = new JButton("Disco");
        btnDisco.addActionListener(e -> {
            if(!discoActivo){
                fondo.activar();
                discoActivo = true;
                btnDisco.setText("Undisco");
            } else {
                fondo.detener();
                discoActivo = false;
                btnDisco.setText("Disco");;
            }
            lienzo.repaint();
        });
        controles.add(btnDisco);
        for(String name : new String[]{"A", "B"}){
            JButton btnClonar = new JButton("Clonar "+ name);
            btnClonar.addActionListener(e -> {
                pista.clonar(name);});
            controles.add(btnClonar);
        }
        //v3.0.1
        //3 versiones para el dia viernes
        //4.0.1 en lugar de hacer cuadrados hago otra cosa (cambios a la interfaz, cualquier cambio)
        //4.0.2 propuesta de cambio personal
        //4.0.3 propuesta adicional de cambio personal
        //README: DESCRIBIR que HACE LA VERSION 3, VERSION 2,
        controles.add(estado);
        //FRAME: Se agrega panel CONTROLES
        JButton btnFantasma = new JButton("Estela fantasma");
        btnFantasma.addActionListener(e -> {
            efectoFantasma = !efectoFantasma;
            btnFantasma.setText(efectoFantasma ?  "Desactivar fantasma": "Modo fantasma");
            lienzo.repaint();
        } );
        controles.add(btnFantasma);
        add(controles, BorderLayout.SOUTH);
        Timer refresco = new Timer(30, null);
        refresco.addActionListener(e -> {
            Pista.Vista vista = pista.vista();
            actualizarMouse(vista);
            int altura = Math.max(300, 45+vista.corredores().size()*ALTO);
            if(lienzo.getPreferredSize().height != altura){
                lienzo.setPreferredSize(new Dimension(IZQ+pista.meta()+65, altura));
                lienzo.revalidate(); //le dice al componente que debe CALCULAR
                //la DISTRIBUCION porque el tamaño cambio
            } 
            
            lienzo.repaint();
            //vuelve a DIBUJAR SOLAMENTE EL LIENZO
            if(vista.ganador() != null){
                //si YA GANO
                estado.setText("Ganador: " + vista.ganador());
                refresco.stop(); //TIMER DE LA VISTA
            }
        });
        refresco.start();

        JButton btnReiniciar = new JButton("Reiniciar");
        btnReiniciar.addActionListener(e -> {
            pista.reiniciar();
            timerTransformacion.stop();
            progresoTransformacion = 0f;
            estado.setText("En carrera...");
            refresco.restart();
            lienzo.repaint();
        });
        controles.add(btnReiniciar);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }
    private void dibujar(Graphics g, Pista.Vista vista) {
        int metaX = IZQ + pista.meta();
        g.setColor(Color.BLACK);
        g.drawString("META", metaX-15, 18);
        g.setColor(Color.LIGHT_GRAY);
        g.drawLine(metaX, 25, metaX, lienzo.getHeight());
        int y = 35;
        for(Pista.Estado c: vista.corredores()){
            g.setColor(Color.DARK_GRAY);
            g.drawString(c.nombre(), 8, y+19);
            g.setColor(Color.LIGHT_GRAY);
            g.drawLine(IZQ, y+35, metaX, y+35);
            g.setColor(c.color());
            dibujarTransformacion(g, c, y);
            y += ALTO;
        }
    }
    public void dibujarTriangulos(Graphics g, Pista.Estado c, int y){
        g.setColor(c.color());
        int[] xPuntos = { //arreglo de los valores para DIBUJAR TRIANGULOS
            IZQ + c.x(),
            IZQ + c.x(),
            IZQ + c.x() + Pista.LADO
        };
        int[] yP = {
            y,
            y + Pista.LADO,
            y + Pista.LADO/2
        };
        
        g.fillPolygon(xPuntos, yP, 3);
    }
    private void actualizarMouse(Pista.Vista vista){
        String seleccionado = null;
        int y = 35;
        for(Pista.Estado c : vista.corredores()){
            Rectangle cuadrado = new Rectangle(IZQ+c.x(), y, Pista.LADO, Pista.LADO);
            if(mouse != null && cuadrado.contains(mouse)){
                seleccionado = c.nombre();
            }
            y+= ALTO;
        }
        pista.acelerar(seleccionado);
    }
    private void dibujarTransformacion(Graphics g, Pista.Estado c, int y){
        if(efectoFantasma){
            dibujarFantasma(g, c, y); //la estela SEGUIRA el movimiendo del CORREDOR
        }
        int tam = Pista.LADO;
        int[] xCuadrado = {
            IZQ + c.x(),
            IZQ + c.x() + tam,
            IZQ + c.x() + tam,
            IZQ + c.x()
        };
        int[] yCuadrado = {
            y,
            y,
            y + tam,
            y + tam
        };
        int[] xTriangulo = {
            IZQ + c.x(),
            IZQ + c.x(),
            IZQ + c.x() + tam,
            IZQ + c.x()
        };
        int[] yTriangulo = {
            y,
            y + tam,
            y + tam/2,
            y
        };
        int[] xActual = new int[4];
        int[] yActual = new int[4];
        for(int i = 0; i < 4; i++){
            xActual[i] = (int) (xCuadrado[i] + (xTriangulo[i] - xCuadrado[i])* progresoTransformacion);
            yActual[i] = (int) (yCuadrado[i] + (yTriangulo[i] - yCuadrado[i])*progresoTransformacion);
        }
        g.setColor(c.color());
        g.fillPolygon(xActual, yActual, 4);
    }
    public void prueba() {
        FondoNormal fondoPrueba = new FondoNormal();
    }
    public void dibujarFantasma(Graphics g, Pista.Estado c, int y){
        Graphics2D graph2D = (Graphics2D) g.create();
        int[] desplazamientos = {24, 16, 8};
        float[] transparencias = {0.12f, 0.25f, 0.40f};
        for(int i = 0; i < desplazamientos.length; i++){
            Graphics2D copiaG = (Graphics2D) graph2D.create();
            copiaG.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, transparencias[i]));
            copiaG.translate(-desplazamientos[i], 0);
            copiaG.setColor(c.color());
            int tam = Pista.LADO;
            if(progresoTransformacion < 0.5f){
                copiaG.fillRect(IZQ + c.x(), y, tam, tam);
            } else {
                int[] x = {
                    IZQ + c.x(),
                    IZQ + c.x(),
                    IZQ + c.x() + tam
                };
                int[] yp = {
                    y, y+tam, y + tam/2
                };
                copiaG.fillPolygon(x, yp, 3);
            }
            copiaG.dispose();
        }
    }
    
}
