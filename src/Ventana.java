import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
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

public class Ventana extends JFrame{
    private final Pista pista;
    private final JPanel lienzo;

    private final JLabel estado;
    private static final int IZQ = 65;
    private static  final int ALTO = 55;
    private Point mouse;

    public Ventana(Pista pista){
        super("Carrera de Hilos");
        this.pista= pista;
        estado = new JLabel();
        lienzo = new JPanel(){
            @Override
            protected void paintComponent(Graphics g){
                super.paintComponent(g);
                dibujar(g, pista.vista());
            }
        };
        lienzo.setBackground(Color.WHITE);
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
        JPanel controles = new JPanel();

        for(String name : new String[]{"A", "B"}){
            JButton btnClonar = new JButton("Clonar "+ name);
            btnClonar.addActionListener(e -> {
                pista.clonar(name);});
            controles.add(btnClonar);
        }
        //v3.0.1
        controles.add(estado);
        //FRAME: Se agrega panel CONTROLES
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
            g.fillRect(IZQ+c.x(), y, Pista.LADO, Pista.LADO);
            y += ALTO;
        }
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
    
}
