import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Random;

public class PlaneWar extends JPanel implements KeyListener, Runnable {
    private static final long serialVersionUID = 1L;
    private static final int WIDTH = 600;
    private static final int HEIGHT = 800;
    private Rectangle plane = new Rectangle(WIDTH / 2, HEIGHT - 100, 50, 50);
    private ArrayList<Rectangle> planes = new ArrayList<Rectangle>();
    private ArrayList<Integer> planeSpeeds = new ArrayList<Integer>();
    private int score = 0;
    private boolean isOver = false;

    public PlaneWar() {
        initPlanes();
    }

    private void initPlanes() {
        for (int i = 0; i < 5; i++) {
            Rectangle rect = new Rectangle();
            rect.x = new Random().nextInt(WIDTH - 50);
            rect.y = -50;
            rect.width = 50;
            rect.height = 50;
            planes.add(rect);
            planeSpeeds.add(new Random().nextInt(5) + 1);
        }
    }

    @Override
    public void paint(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 10, 20);
        g.setColor(Color.RED);
        g.fillRect(plane.x, plane.y, plane.width, plane.height);
        g.setColor(Color.WHITE);
        for (Rectangle rect : planes) {
            g.fillRect(rect.x, rect.y, rect.width, rect.height);
        }
        if (isOver) {
            g.setColor(Color.WHITE);
            g.drawString("Game Over!", 250, 400);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            if (plane.x > 0) {
                plane.x -= 10;
            }
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            if (plane.x < WIDTH - plane.width) {
                plane.x += 10;
            }
        }
    }

    @Override
    public void run() {
        while (true) {
            for (int i = 0; i < planes.size(); i++) {
                Rectangle rect = planes.get(i);
                rect.y += planeSpeeds.get(i);
                if (rect.y >= HEIGHT) {
                    rect.x = new Random().nextInt(WIDTH - 50);
                    rect.y = -50;
                    planeSpeeds.set(i, new Random().nextInt(5) + 1);
                    score++;
                }
                if (plane.intersects(rect)) {
                    isOver = true;
                }
            }
            repaint();
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Plane War");
        PlaneWar game = new PlaneWar();
        frame.add(game);
        frame.setSize(WIDTH, HEIGHT);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setVisible(true);
        frame.addKeyListener(game);
        new Thread(game).start();
    }
}