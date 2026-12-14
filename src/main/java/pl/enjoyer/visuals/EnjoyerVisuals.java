package pl.enjoyer.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class EnjoyerVisuals implements ClientModInitializer {
    public static KeyBinding openKey;
    public static LivingEntity target;
    public static long lastHit = 0;
    private static boolean killHandled = false;

    @Override
    public void onInitializeClient() {
        Config.load();
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.enjoyervisuals.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.enjoyervisuals"));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity le) {
                target = le;
                lastHit = System.currentTimeMillis();
                killHandled = false;
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) mc.setScreen(new ConfigScreen(null));

            if (target != null) {
                boolean dead = target.isDead() || target.getHealth() <= 0f;
                if (dead && !killHandled && System.currentTimeMillis() - lastHit < 5000) {
                    killHandled = true;
                    KillEffects.trigger(mc, target);
                }
                if (System.currentTimeMillis() - lastHit > 6000 || target.isRemoved()) {
                    if (!killHandled && target.isRemoved() && System.currentTimeMillis() - lastHit < 3000) {
                        KillEffects.trigger(mc, target);
                    }
                    target = null;
                }
            }
        });

        HudRenderCallback.EVENT.register(HudRenderer::render);
    }
}
