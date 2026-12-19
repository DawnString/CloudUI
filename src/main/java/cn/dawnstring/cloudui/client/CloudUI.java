package cn.dawnstring.cloudui.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

@Mod(value = "cloudui", dist = Dist.CLIENT)
public final class CloudUI {
    private final KeyMapping open = new KeyMapping("key.cloudui.open", GLFW.GLFW_KEY_U, "key.categories.cloudui");

    public CloudUI(IEventBus bus) {
        bus.addListener(this::register);
        NeoForge.EVENT_BUS.addListener(this::tick);
    }

    private void register(RegisterKeyMappingsEvent event) {
        event.register(open);
    }

    private void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (open.consumeClick()) {
            if (mc.player != null && mc.screen == null) mc.setScreen(new CloudScreen());
        }
    }
}
