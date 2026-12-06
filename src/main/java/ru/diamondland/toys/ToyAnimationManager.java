package ru.diamondland.toys;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.util.Transformation;
import org.joml.*;
import java.util.*;

public final class ToyAnimationManager {
    private final DiamondToysPlugin plugin;

    public ToyAnimationManager(DiamondToysPlugin plugin) {
        this.plugin = plugin;
    }

    public void react(ItemDisplay display, String toyId, Location at) {
        if (!display.isValid()) return;

        display.setInterpolationDelay(0);
        display.setInterpolationDuration(6);

        float tilt = switch (toyId) {
            case "penguin", "cat", "bear", "polar_bear", "reindeer" -> 0.18f;
            case "gift", "music_box" -> 0.10f;
            default -> 0.08f;
        };

        display.setTransformation(new Transformation(
            new Vector3f(0, 0, 0),
            new AxisAngle4f(tilt, new Vector3f(0, 0, 1)),
            new Vector3f(1.05f, 1.05f, 1.05f),
            new AxisAngle4f()
        ));

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (display.isValid()) {
                display.setInterpolationDelay(0);
                display.setInterpolationDuration(8);

                display.setTransformation(new Transformation(
                    new Vector3f(0, 0, 0),
                    new AxisAngle4f(),
                    new Vector3f(1, 1, 1),
                    new AxisAngle4f()
                ));
            }
        }, 7L);

        if (plugin.getConfig().getBoolean("settings.particles", true)) {
            Particle particle = toyId.equals("cat")
                ? Particle.HEART
                : toyId.equals("ice_dragon")
                    ? Particle.SNOWFLAKE
                    : Particle.HAPPY_VILLAGER;

            at.getWorld().spawnParticle(
                particle,
                at.clone().add(0, 0.65, 0),
                toyId.equals("cat") ? 4 : 8,
                0.22, 0.25, 0.22, 0.01
            );
        }

        if (plugin.getConfig().getBoolean("settings.sounds", true)) {
            Sound sound = toyId.equals("cat")
                ? Sound.ENTITY_CAT_PURR
                : toyId.equals("gift")
                    ? Sound.ENTITY_ITEM_PICKUP
                    : Sound.BLOCK_AMETHYST_BLOCK_CHIME;

            at.getWorld().playSound(at, sound, 0.65f, 1.2f);
        }
    }

    public void idle(ItemDisplay display, long tick) {
        if (!plugin.getConfig().getBoolean("settings.idle-animation", true)
                || !display.isValid()) return;

        float angle = (float) java.lang.Math.sin(tick / 14.0) * 0.035f;

        display.setInterpolationDuration(10);
        display.setInterpolationDelay(0);

        display.setTransformation(new Transformation(
            new Vector3f(0, (float) java.lang.Math.sin(tick / 18.0) * 0.025f, 0),
            new AxisAngle4f(angle, new Vector3f(0, 1, 0)),
            new Vector3f(1, 1, 1),
            new AxisAngle4f()
        ));
    }
}
