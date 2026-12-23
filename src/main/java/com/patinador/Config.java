package com.patinador;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/aldeaopatinador.properties */
public final class Config {
    public static int searchRadius = 16;
    public static int minTrickTicks = 60;
    public static int maxTrickTicks = 180;
    public static double maxSpeed = 0.22;

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(PatinadorMod.ID + ".properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (var in = Files.newInputStream(file)) {
                    p.load(in);
                }
            } else {
                Files.writeString(file, "raioBusca=16\nintervaloTruqueMin=60\nintervaloTruqueMax=180\nvelocidadeMax=0.22\n");
            }
            searchRadius = Math.clamp(Integer.parseInt(p.getProperty("raioBusca", "16").trim()), 4, 32);
            minTrickTicks = Math.max(20, Integer.parseInt(p.getProperty("intervaloTruqueMin", "60").trim()));
            maxTrickTicks = Math.max(minTrickTicks, Integer.parseInt(p.getProperty("intervaloTruqueMax", "180").trim()));
            maxSpeed = Math.clamp(Double.parseDouble(p.getProperty("velocidadeMax", "0.22").trim()), 0.08, 0.4);
        } catch (IOException | NumberFormatException e) {
            System.err.println("[aldeaopatinador] configuração inválida: " + e.getMessage());
        }
    }
}
