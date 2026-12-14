package pl.enjoyer.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class KillEffects {
    public static void trigger(MinecraftClient mc, LivingEntity e) {
        if (mc.world == null || mc.player == null) return;
        Config c = Config.I;

        SoundEvent s = switch (c.killSound) {
            case 0 -> SoundEvents.ENTITY_PLAYER_LEVELUP;
            case 1 -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            case 2 -> SoundEvents.BLOCK_NOTE_BLOCK_BELL.value();
            case 3 -> SoundEvents.BLOCK_ANVIL_LAND;
            case 4 -> SoundEvents.ENTITY_WITHER_DEATH;
            default -> null;
        };
        if (s != null) mc.world.playSound(mc.player, mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                s, net.minecraft.sound.SoundCategory.PLAYERS, c.killVolume, 1f);

        ParticleEffect p = switch (c.killEffect) {
            case 0 -> ParticleTypes.TOTEM_OF_UNDYING;
            case 1 -> ParticleTypes.FLAME;
            case 2 -> ParticleTypes.HEART;
            case 3 -> ParticleTypes.CRIT;
            case 4 -> ParticleTypes.LARGE_SMOKE;
            default -> null;
        };
        if (p != null) {
            for (int i = 0; i < 40; i++) {
                double dx = (mc.world.random.nextDouble() - 0.5) * 0.8;
                double dy = mc.world.random.nextDouble() * 0.6;
                double dz = (mc.world.random.nextDouble() - 0.5) * 0.8;
                mc.world.addParticle(p, e.getX(), e.getY() + e.getHeight() / 2, e.getZ(), dx, dy, dz);
            }
        }
    }
}
