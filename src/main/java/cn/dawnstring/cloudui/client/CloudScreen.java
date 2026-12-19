package cn.dawnstring.cloudui.client;

import cn.dawnstring.cloudui.core.*;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public final class CloudScreen extends Screen {
    private final Card card = new Card(Page.demo());
    private DynamicTexture texture;
    private ResourceLocation id;
    private int left, top, w, h, uploaded = -1;

    public CloudScreen() { super(Component.literal("CloudUI")); }

    @Override protected void init() {
        release();
        var window = minecraft.getWindow();
        double scale = Math.min(1.5, Math.min(window.getWidth() * .90 / Card.W,
                window.getHeight() * .86 / Card.H));
        w = Math.max(1, (int) Math.round(Card.W * scale));
        h = Math.max(1, (int) Math.round(Card.H * scale));
        left = (window.getWidth() - w) / 2;
        top = (window.getHeight() - h) / 2;
        texture = new DynamicTexture(w, h, false);
        id = minecraft.getTextureManager().register("cloudui", texture);
    }

    private double localX(double x) {
        return (x * minecraft.getWindow().getWidth() / width - left) * Card.W / w;
    }
    private double localY(double y) {
        return (y * minecraft.getWindow().getHeight() / height - top) * Card.H / h;
    }

    @Override public void mouseMoved(double x, double y) {
        card.move(localX(x),localY(y));
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && card.click(localX(x), localY(y))) return true;
        return super.mouseClicked(x,y,button);
    }

    @Override public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER) {
            card.cycle();
            return true;
        }
        return super.keyPressed(key,scanCode,modifiers);
    }

    private void refresh() {
        if (uploaded == card.revision()) return;
        var frame = card.paint(w,h);
        var image = texture.getPixels();
        if (image == null) return;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                // Java2D ARGB -> NativeImage ABGR
                int c = frame.getRGB(x,y);
                image.setPixelRGBA(x,y,(c & 0xff00ff00) | ((c & 255) << 16) | ((c >>> 16) & 255));
            }
        }
        texture.upload();
        uploaded = card.revision();
    }

    @Override public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        gui.fill(0,0,width,height,0x88081220);
        gui.flush();
        refresh();
        var window = minecraft.getWindow();
        gui.pose().pushPose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            gui.pose().scale((float)width/window.getWidth(),(float)height/window.getHeight(),1);
            gui.blit(id,left,top,0f,0f,w,h,w,h);
        } finally {
            gui.pose().popPose();
            RenderSystem.disableBlend();
        }
    }

    private void release() {
        if (id != null) minecraft.getTextureManager().release(id);
        id = null;
        texture = null;
        uploaded = -1;
    }

    @Override public void removed() { release(); }
    @Override public boolean isPauseScreen() { return false; }
}
