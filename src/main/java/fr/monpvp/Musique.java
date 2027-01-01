package fr.monpvp;

import net.fabricmc.loader.api.FabricLoader;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class Musique {
    private static Clip clip;
    private static int index = 0;

    public static Path dossier() {
        Path folder = FabricLoader.getInstance().getGameDir().resolve("musiques");
        try {
            Files.createDirectories(folder);
        } catch (Exception ignored) {
        }
        return folder;
    }

    public static List<Path> liste() {
        try (Stream<Path> files = Files.list(dossier())) {
            return files.filter(p -> p.toString().toLowerCase().endsWith(".wav")).sorted().toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    public static void stop() {
        if (clip != null) {
            clip.close();
            clip = null;
        }
        index = 0;
    }

    public static String jouer(int numero) {
        List<Path> songs = liste();
        if (numero >= songs.size()) return "Aucun morceau";
        stop();
        index = numero + 1;
        Path song = songs.get(numero);
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(song.toFile())) {
            clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
            return "Lecture : " + song.getFileName();
        } catch (Exception e) {
            return "Impossible de lire ce fichier";
        }
    }

    // F7 : morceau suivant ; après le dernier, on coupe le son.
    public static String suivant() {
        int total = liste().size();
        if (total == 0) return "Ajoute des fichiers .wav dans le dossier musiques";
        if (index >= total) {
            stop();
            return "Musique arrêtée";
        }
        return jouer(index);
    }

    public static boolean enLecture() {
        return clip != null && clip.isRunning();
    }

    public static float progression() {
        if (clip == null || clip.getFrameLength() <= 0) return 0;
        return Math.min(1f, (float) clip.getFramePosition() / clip.getFrameLength());
    }

    public static void pauseOuLecture() {
        if (clip == null) {
            jouer(0);
        } else if (clip.isRunning()) {
            clip.stop();
        } else {
            if (clip.getFramePosition() >= clip.getFrameLength()) clip.setFramePosition(0);
            clip.start();
        }
    }
}
