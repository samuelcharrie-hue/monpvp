package fr.monpvp;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.Util;

public class PanelScreen extends Screen {
    private static final int W = 230, H = 190;
    private static final int BLANC = 0xFFFFFFFF, NOIR = 0xFF1A1426, GRIS = 0xFF77718A;
    private static final int VIOLET = 0xFF8B2CF5, LIGNE = 0xFFE4DFF0, OFF = 0xFFB9B5C6;

    private static boolean performance = false;
    private int defilement = 0;
    private static Runnable restaurer = () -> {};

    public PanelScreen() {
        super(Component.literal("Paramètres Client"));
    }

    private float taille() {
        return Math.max(1f, Math.min(2f, Math.min(width / (W + 40f), height / (H + 70f))));
    }
    private int gauche() { return 0; }
    private int haut() { return 0; }
    private float origineX() { return (width - W * taille()) / 2f; }
    private float origineY() { return Math.max(4f, (height - H * taille()) / 2f); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = gauche(), y = haut();
        int sx = (int) ((mouseX - origineX()) / taille());
        int sy = (int) ((mouseY - origineY()) / taille());
        g.pose().pushMatrix();
        g.pose().translate(origineX(), origineY());
        g.pose().scale(taille(), taille());
        arrondi(g, x + 4, y + 5, W, H, 0x55000000);
        cadre(g, x, y, W, H);
        g.fill(x + 2, y, x + W - 2, y + 33, VIOLET);
        g.fill(x, y + 2, x + W, y + 33, VIOLET);
        String[][] lignes = {
                {"Compteur FPS", "Afficher ou masquer le FPS"},
                {"Ping", "Afficher ou masquer le ping"},
                {"Mode Performance", "Optimise les performances"},
                {"Ma Musique", "Écouter votre musique"},
                {"Bot d'entraînement", "Faire apparaître (solo)"},
                {"Programmer le bot", "Ouvre le fichier bot.txt"}
        };
        for (int i = 0; i < 4; i++) {
            int n = i + defilement, ly0 = y + 35 + i * 29;
            if (sy >= ly0 && sy < ly0 + 29 && sx >= x && sx < x + W) {
                g.fill(x + 4, ly0 + 1, x + W - 4, ly0 + 28, 0xFFF3ECFF);
            }
            ligne(g, ly0, lignes[n][0], lignes[n][1]);
            if (n == 0) bouton(g, ly0, MonPvp.showFps);
            else if (n == 1) bouton(g, ly0, MonPvp.showPing);
            else if (n == 2) bouton(g, ly0, performance);
            else g.text(font, ">", x + W - 20, ly0 + 10, VIOLET, false);
        }
        // barre de défilement
        g.fill(x + W - 4, y + 36, x + W - 2, y + 151, LIGNE);
        g.fill(x + W - 4, y + 36 + defilement * 19, x + W - 2, y + 113 + defilement * 19, VIOLET);

        g.fill(x + 20, y + 158, x + W - 20, y + 180, VIOLET);
        g.fill(x + 21, y + 159, x + W - 21, y + 179, 0xFFF3ECFF);
        g.text(font, "Fermer", x + (W - font.width("Fermer")) / 2, y + 165, NOIR, false);

        g.pose().popMatrix();

        // Mini lecteur en bas à droite
        int lx = width - 156, ly = height - 46;
        cadre(g, lx, ly, 150, 40);
        g.text(font, "Ma Musique", lx + 8, ly + 7, NOIR, false);
        g.text(font, Musique.enLecture() ? "En lecture..." : "En pause", lx + 8, ly + 18, VIOLET, false);
        g.text(font, Musique.enLecture() ? "II" : "▶", lx + 112, ly + 12, NOIR, false);
        g.text(font, "■", lx + 132, ly + 12, NOIR, false);
        g.fill(lx + 8, ly + 31, lx + 142, ly + 33, LIGNE);
        g.fill(lx + 8, ly + 31, lx + 8 + (int) (134 * Musique.progression()), ly + 33, VIOLET);
    }

    private void cadre(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        arrondi(g, x - 1, y - 1, w + 2, h + 2, VIOLET);
        arrondi(g, x, y, w, h, BLANC);
    }

    private static void arrondi(GuiGraphicsExtractor g, int x, int y, int w, int h, int couleur) {
        g.fill(x + 2, y, x + w - 2, y + 1, couleur);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, couleur);
        g.fill(x, y + 2, x + w, y + h - 2, couleur);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, couleur);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, couleur);
    }

    private void ligne(GuiGraphicsExtractor g, int y, String titre, String texte) {
        int x = gauche();
        g.fill(x + 8, y, x + W - 8, y + 1, LIGNE);
        g.text(font, titre, x + 12, y + 6, NOIR, false);
        g.text(font, texte, x + 12, y + 17, GRIS, false);
    }

    private void bouton(GuiGraphicsExtractor g, int y, boolean actif) {
        int x = gauche() + W - 44;
        g.fill(x, y + 8, x + 34, y + 22, actif ? VIOLET : OFF);
        int rond = actif ? x + 21 : x + 1;
        g.fill(rond, y + 9, rond + 12, y + 21, BLANC);
    }

    private static boolean dans(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double ex = event.x(), ey = event.y();
        double mx = (ex - origineX()) / taille(), my = (ey - origineY()) / taille();
        int x = gauche(), y = haut();
        int lx = width - 156, ly = height - 46;

        if (dans(ex, ey, lx + 106, ly + 6, 20, 20)) Musique.pauseOuLecture();
        else if (dans(ex, ey, lx + 128, ly + 6, 18, 20)) Musique.stop();
        else if (dans(mx, my, x + W - 22, y + 4, 18, 18) || dans(mx, my, x + 20, y + 158, W - 40, 22)) onClose();
        else if (dans(mx, my, x, y + 35, W, 116)) cliquerLigne((int) ((my - y - 35) / 29) + defilement);
        else return super.mouseClicked(event, doubleClick);
        return true;
    }

    private void cliquerLigne(int n) {
        if (n == 0) MonPvp.showFps = !MonPvp.showFps;
        else if (n == 1) MonPvp.showPing = !MonPvp.showPing;
        else if (n == 2) basculerPerformance();
        else if (n == 3) Util.getPlatform().openPath(Musique.dossier());
        else if (n == 4) {
            Bot.apparaitre(minecraft);
            onClose();
        } else Util.getPlatform().openPath(Bot.fichier());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        defilement = Math.max(0, Math.min(2, defilement - (int) Math.signum(scrollY)));
        return true;
    }

    private void basculerPerformance() {
        Options o = minecraft.options;
        performance = !performance;
        if (!performance) {
            restaurer.run();
            o.save();
            return;
        }
        var distance = o.renderDistance().get();
        var simulation = o.simulationDistance().get();
        var nuages = o.cloudStatus().get();
        var particules = o.particles().get();
        var ombres = o.entityShadows().get();
        var vsync = o.enableVsync().get();
        var fps = o.framerateLimit().get();
        var entites = o.entityDistanceScaling().get();
        var biomes = o.biomeBlendRadius().get();
        var textures = o.mipmapLevels().get();
        var lumiere = o.ambientOcclusion().get();
        restaurer = () -> {
            o.renderDistance().set(distance);
            o.simulationDistance().set(simulation);
            o.cloudStatus().set(nuages);
            o.particles().set(particules);
            o.entityShadows().set(ombres);
            o.enableVsync().set(vsync);
            o.framerateLimit().set(fps);
            o.entityDistanceScaling().set(entites);
            o.biomeBlendRadius().set(biomes);
            o.mipmapLevels().set(textures);
            o.ambientOcclusion().set(lumiere);
        };
        o.renderDistance().set(4);
        o.simulationDistance().set(5);
        o.cloudStatus().set(CloudStatus.OFF);
        o.particles().set(ParticleStatus.MINIMAL);
        o.entityShadows().set(false);
        o.enableVsync().set(false);
        o.framerateLimit().set(260);
        o.entityDistanceScaling().set(0.5);
        o.biomeBlendRadius().set(0);
        o.mipmapLevels().set(0);
        o.ambientOcclusion().set(false);
        o.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
