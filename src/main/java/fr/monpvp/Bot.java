package fr.monpvp;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

// Bot d'entraînement : seulement dans un monde solo.
public class Bot {
    public static Path fichier() {
        Path f = FabricLoader.getInstance().getGameDir().resolve("bot.txt");
        try {
            if (!Files.exists(f)) Files.writeString(f, "nom=MonBot\nvie=20\nvitesse=0.25\ndegats=2\n");
        } catch (Exception ignored) {
        }
        return f;
    }

    private static double nombre(Properties p, String cle, double defaut, double max) {
        try {
            double v = Double.parseDouble(p.getProperty(cle, "").trim());
            return Math.max(0, Math.min(max, v));
        } catch (NumberFormatException e) {
            return defaut;
        }
    }

    public static void apparaitre(Minecraft client) {
        var server = client.getSingleplayerServer();
        if (server == null || client.player == null) return;
        Properties p = new Properties();
        try (var lecteur = Files.newBufferedReader(fichier())) {
            p.load(lecteur);
        } catch (Exception ignored) {
        }
        String nom = p.getProperty("nom", "MonBot").replaceAll("[^\\p{L}0-9 _-]", "");
        double vie = Math.max(1, nombre(p, "vie", 20, 1000));
        String invocation = String.format(Locale.ROOT,
                "summon minecraft:husk ~4 ~ ~ {Tags:[\"monpvp_bot\"],CustomName:\"%s\",Health:%.1ff,attributes:["
                        + "{id:\"minecraft:max_health\",base:%.1f},{id:\"minecraft:movement_speed\",base:%.3f},"
                        + "{id:\"minecraft:attack_damage\",base:%.1f}]}",
                nom, vie, vie, nombre(p, "vitesse", 0.25, 1), nombre(p, "degats", 2, 100));
        String joueur = client.player.getScoreboardName();
        server.execute(() -> {
            var source = server.createCommandSourceStack().withSuppressedOutput();
            server.getCommands().performPrefixedCommand(source, "kill @e[tag=monpvp_bot]");
            server.getCommands().performPrefixedCommand(source, "execute at " + joueur + " run " + invocation);
        });
    }
}
