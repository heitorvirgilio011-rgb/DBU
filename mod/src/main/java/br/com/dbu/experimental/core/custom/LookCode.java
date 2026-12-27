package br.com.dbu.experimental.core.custom;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.CRC32;

/**
 * Código curto de visual (aparência e aura), sempre com 53 caracteres.
 * Códigos antigos continuam lidos: DBU1 (47 caracteres, sem traço) e DBU2 (52, sem estilo de olho).
 * O CRC32 pega erro de digitação, não fraude: o servidor valida o resultado como qualquer outra entrada.
 */
public final class LookCode {
    public static final String PREFIX = "DBU3-";
    private static final int NOW = 3;
    public static final int MAX_LENGTH = 64;
    /** Bytes de dados de cada versão; o índice é o número da versão. */
    private static final int[] DATA = {0, 27, 31, 32};

    public record Look(Appearance appearance, AuraConfig aura) {
        public Look { Checks.present(appearance, aura); }
        public Customization applyTo(Customization c) { return c.with(appearance).with(aura); }
    }
    /** look é null quando ok=false. */
    public record Result(boolean ok, Look look, String message) {}

    private LookCode() {}

    public static String encode(Customization c) { return encode(new Look(c.appearance(), c.aura())); }
    public static String encode(Look look) { return encode(look, NOW); }

    private static String encode(Look look, int version) {
        Appearance a = look.appearance();
        AuraConfig u = look.aura();
        String prefix = "DBU" + version + "-";
        int data = DATA[version];
        ByteBuffer b = ByteBuffer.allocate(data + 4);
        color(b, a.skin()); b.put((byte) a.hair().code()); color(b, a.hairColor()); color(b, a.eyes());
        b.put((byte) a.height()).put((byte) a.build()).put((byte) a.outfit().code());
        color(b, a.outfitPrimary()); color(b, a.outfitSecondary());
        color(b, u.primary()); color(b, u.secondary());
        b.put((byte) u.shape().code()).put((byte) u.intensity());
        if (version >= 2) { b.put((byte) a.trait().code()); color(b, a.traitColor()); }
        if (version >= 3) b.put((byte) a.eyeStyle().code());
        b.putInt(crc(prefix, b.array(), data));
        return prefix + Base64.getUrlEncoder().withoutPadding().encodeToString(b.array());
    }

    public static Result decode(String raw) {
        if (raw == null || raw.length() > MAX_LENGTH) return fail("Código vazio ou longo demais.");
        String s = raw.strip();
        if (!s.matches("(?s)DBU[1-" + NOW + "]-.*"))
            return fail(s.matches("DBU[0-9]+-.*") ? "Código feito em outra versão do mod." : "Isto não é um código de visual.");
        int version = s.charAt(3) - '0', data = DATA[version];
        String prefix = s.substring(0, PREFIX.length());
        if (s.length() != prefix.length() + ((data + 4) * 8 + 5) / 6) return fail("Código incompleto ou com caracteres a mais.");
        byte[] bytes;
        try { bytes = Base64.getUrlDecoder().decode(s.substring(prefix.length())); }
        catch (IllegalArgumentException ex) { return fail("Código com caractere inválido."); }
        ByteBuffer b = ByteBuffer.wrap(bytes);
        if (bytes.length != data + 4 || b.getInt(data) != crc(prefix, bytes, data)) return fail("Código com erro. Copie de novo.");
        try {
            Appearance a = new Appearance(color(b), hair(b), color(b), color(b), u8(b), u8(b), outfit(b), color(b), color(b));
            AuraConfig u = new AuraConfig(color(b), color(b), shape(b), u8(b));
            if (version >= 2) a = a.withTrait(trait(b), color(b));
            if (version >= 3) a = a.withEyeStyle(eyeStyle(b));
            Look look = new Look(a, u);
            // Cada visual tem um único código por versão: recusa bits de sobra alterados.
            return encode(look, version).equals(s) ? new Result(true, look, "Visual lido.") : fail("Código com erro. Copie de novo.");
        } catch (IllegalArgumentException ex) { return fail("Código com opção desconhecida ou fora do limite."); }
    }

    private static Result fail(String message) { return new Result(false, null, message); }
    private static int crc(String prefix, byte[] bytes, int data) {
        CRC32 crc = new CRC32();
        crc.update(prefix.getBytes(StandardCharsets.US_ASCII));
        crc.update(bytes, 0, data);
        return (int) crc.getValue();
    }
    private static void color(ByteBuffer b, Rgb c) {
        b.put((byte) (c.value() >> 16)).put((byte) (c.value() >> 8)).put((byte) c.value());
    }
    private static Rgb color(ByteBuffer b) { return new Rgb(u8(b) << 16 | u8(b) << 8 | u8(b)); }
    private static int u8(ByteBuffer b) { return b.get() & 0xFF; }
    private static HairStyle hair(ByteBuffer b) { return CodedOption.byCode(HairStyle.class, u8(b)).orElseThrow(IllegalArgumentException::new); }
    private static OutfitStyle outfit(ByteBuffer b) { return CodedOption.byCode(OutfitStyle.class, u8(b)).orElseThrow(IllegalArgumentException::new); }
    private static AuraShape shape(ByteBuffer b) { return CodedOption.byCode(AuraShape.class, u8(b)).orElseThrow(IllegalArgumentException::new); }
    private static EyeStyle eyeStyle(ByteBuffer b) { return CodedOption.byCode(EyeStyle.class, u8(b)).orElseThrow(IllegalArgumentException::new); }
    private static RaceTrait trait(ByteBuffer b) { return CodedOption.byCode(RaceTrait.class, u8(b)).orElseThrow(IllegalArgumentException::new); }
}
