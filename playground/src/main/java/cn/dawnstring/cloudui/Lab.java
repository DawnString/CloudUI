package cn.dawnstring.cloudui;

import cn.dawnstring.cloudui.core.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public final class Lab extends JPanel {
    private final Card card = new Card(Page.demo());

    private Lab() {
        setPreferredSize(new Dimension(720,390));
        setBackground(new Color(0x091621));
        var mouse = new MouseAdapter() {
            double x(MouseEvent e) { return e.getX() * (double)Card.W / getWidth(); }
            double y(MouseEvent e) { return e.getY() * (double)Card.H / getHeight(); }
            @Override public void mouseMoved(MouseEvent e) {
                if (card.move(x(e), y(e))) repaint();
            }
            @Override public void mouseExited(MouseEvent e) {
                if (card.move(-1,-1)) repaint();
            }
            @Override public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && card.click(x(e),y(e))) repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(card.paint(getWidth(),getHeight()),0,0,null);
    }

    private static void expect(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + name);
    }

    private static void verify() throws Exception {
        var page = Page.demo();
        var c = new Card(page);
        expect(page.text("h1").equals("云间手记"), "UTF-8 template");
        expect(c.size()==16 && c.revision()==0, "initial state");
        expect(!c.click(31,184) && !c.click(448,200), "outside button");
        expect(c.move(32,184) && !c.move(33,185) && c.revision()==1, "hover invalidation");
        expect(c.click(40,200) && c.size()==18, "inside button");
        c.cycle();
        expect(c.size()==20, "large type");
        c.cycle();
        expect(c.size()==16, "wrap around");
        c.move(-1,-1);
        var image = c.paint(720,390);
        expect(image.getRGB(0,0)==0, "transparent corner");
        expect(image.getRGB(300,300)==0xff88e3cf, "button color");
        c.move(200,200);
        expect(c.paint(480,260).getRGB(200,200)==0xffb0f7e8, "hover color");
        var output = new File("build/demo.png");
        output.getParentFile().mkdirs();
        ImageIO.write(image,"png",output);
    }

    public static void main(String[] args) throws Exception {
        if (args.length>0) { verify(); return; }
        SwingUtilities.invokeLater(() -> {
            var window = new JFrame("CloudUI");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(new Lab());
            window.pack();
            window.setResizable(false);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
}
