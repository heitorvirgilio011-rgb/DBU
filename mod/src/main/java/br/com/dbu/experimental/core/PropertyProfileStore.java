package br.com.dbu.experimental.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** Apenas simulador CLI. O adaptador Forge usa NBT, não este formato. */
public final class PropertyProfileStore {
    private PropertyProfileStore() {}
    public static void save(Path file, PlayerProfile p) throws IOException {
        Properties prop = new Properties();
        prop.setProperty("version","1");
        prop.setProperty("race",p.race().id());
        prop.setProperty("tp",Long.toString(p.tp()));
        prop.setProperty("ki",Integer.toString(p.ki()));
        prop.setProperty("mastery",Integer.toString(p.mentalMastery()));
        prop.setProperty("lastMental",Long.toString(p.lastMentalRewardTick()));
        prop.setProperty("lastPhysical",Long.toString(p.lastPhysicalRewardTick()));
        prop.setProperty("lastCharge",Long.toString(p.lastKiChargeTick()));
        prop.setProperty("stage",p.stage().name());
        prop.setProperty("physical",Boolean.toString(p.didPhysical()));
        prop.setProperty("mental",Boolean.toString(p.didMental()));
        prop.setProperty("mentalSkipped",Boolean.toString(p.mentalSkipped()));
        prop.setProperty("rewarded",Boolean.toString(p.missionRewarded()));
        prop.setProperty("originX",Double.toString(p.originX()));
        prop.setProperty("originY",Double.toString(p.originY()));
        prop.setProperty("originZ",Double.toString(p.originZ()));
        prop.setProperty("dimension",p.originDimension());
        Files.createDirectories(file.toAbsolutePath().getParent());
        Path tmp = Files.createTempFile(file.toAbsolutePath().getParent(),"dbu_", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(tmp)) { prop.store(output, "DBU LAB console save"); }
            try { Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
            catch (java.nio.file.AtomicMoveNotSupportedException ex) { Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); }
    }
    public static PlayerProfile load(Path file) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        try {
            if (!"1".equals(p.getProperty("version"))) throw new IllegalArgumentException("unknown version");
            return PlayerProfile.restore(p.getProperty("race"),
                Long.parseLong(p.getProperty("tp")),Integer.parseInt(p.getProperty("ki")),
                Integer.parseInt(p.getProperty("mastery")),Long.parseLong(p.getProperty("lastMental")),
                Long.parseLong(p.getProperty("lastPhysical")),Long.parseLong(p.getProperty("lastCharge")),
                p.getProperty("stage"),Boolean.parseBoolean(p.getProperty("physical")),
                Boolean.parseBoolean(p.getProperty("mental")),Boolean.parseBoolean(p.getProperty("mentalSkipped","false")),Boolean.parseBoolean(p.getProperty("rewarded")),
                Double.parseDouble(p.getProperty("originX")),Double.parseDouble(p.getProperty("originY")),
                Double.parseDouble(p.getProperty("originZ")),p.getProperty("dimension"));
        } catch (RuntimeException ex) { throw new IOException("Save inválido/futuro: preservado sem sobrescrever: " + ex.getMessage(),ex); }
    }
}
