package cn.dawnstring.cloudui.core;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;

/** 页面坐标固定，渲染分辨率由调用方决定。 */
public final class Card {
    public static final int W = 480, H = 260;
    private final Page page;
    private final Font font;
    private final Rectangle button;
    private int step;
    private boolean hover;
    private int revision;

    public Card(Page page) {
        this.page = page;
        int pad = page.px("section.padding");
        button = new Rectangle(pad, H-pad-44, W-2*pad, 44);
        var names = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        String family = java.util.stream.Stream.of("Microsoft YaHei", "PingFang SC", "Noto Sans CJK SC", "Source Han Sans SC")
                .filter(names::contains).findFirst().orElse(Font.SANS_SERIF);
        font = new Font(family, Font.PLAIN, 16);
    }

    public int revision() { return revision; }
    public int size() { return page.px("p.font-size") + step * 2; }
    public boolean move(double x, double y) {
        boolean next = button.contains(x, y);
        if (hover == next) return false;
        hover = next;
        revision++;
        return true;
    }

    public boolean click(double x, double y) {
        if (!button.contains(x, y)) return false;
        cycle();
        return true;
    }

    public void cycle() {
        step = (step + 1) % 3;
        revision++;
    }

    public BufferedImage paint(int width, int height) {
        var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        var g = image.createGraphics();
        try {
            g.scale(width / (double) W, height / (double) H);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int d = 2 * page.px("section.border-radius");
            g.setPaint(new GradientPaint(0,0, page.color("section.background"), W,H, new Color(0x203D51)));
            g.fillRoundRect(0,0,W,H,d,d);
            int x = button.x, gap = page.px("section.gap");
            label(g,"small", page.text("small"),x,x+11);
            label(g,"small", size()+" px",W-x-42,x+11);
            label(g,"h1", page.text("h1"),x,x+44+gap);
            label(g,"p", page.text("p"),x,x+76+2*gap);
            g.setColor(page.color(hover ? "button:hover.background" : "button.background"));
            d = 2 * page.px("button.border-radius");
            g.fillRoundRect(x,button.y,button.width,button.height,d,d);
            label(g,"button",page.text("button"),x+18,button.y+28);
            label(g,"button","+",W-x-30,button.y+28);
        } finally {
            g.dispose();
        }
        return image;
    }

    private void label(Graphics2D g, String tag, String text, int x, int baseline) {
        int px = tag.equals("p") ? size() : page.px(tag+".font-size");
        g.setFont(font.deriveFont(tag.equals("p") ? Font.PLAIN : Font.BOLD, (float) px));
        g.setColor(page.color(tag+".color"));
        g.drawString(text,x,baseline);
    }
}
