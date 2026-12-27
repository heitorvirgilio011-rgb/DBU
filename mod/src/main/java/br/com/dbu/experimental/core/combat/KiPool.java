package br.com.dbu.experimental.core.combat;

import br.com.dbu.experimental.core.PlayerProfile;

/** Fonte única de Ki. Consumir falha sem alterar nada quando o saldo não basta. */
public interface KiPool {
    int ki();
    boolean consume(int amount);

    static KiPool of(PlayerProfile profile) {
        if (profile == null) throw new IllegalArgumentException("profile null");
        return new KiPool() {
            @Override public int ki() { return profile.ki(); }
            @Override public boolean consume(int amount) { return profile.consumeKi(amount); }
        };
    }
}
