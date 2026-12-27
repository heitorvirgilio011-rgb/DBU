package br.com.dbu.experimental.forge;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/** TX158 (27/12/2026): regression test for strict NBT schema validation. */
@GameTestHolder(DbuExperimentalMod.MODID)
@PrefixGameTestTemplate(false)
public final class ProfileStoreGuardGameTests {
    private ProfileStoreGuardGameTests() {}

    @GameTest(template = "empty")
    public static void campoObrigatorioAusenteProtegePerfil(GameTestHelper h) {
        FakePlayer p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "tx158_guard"));
        p.moveTo(h.absolutePos(new BlockPos(1, 2, 1)), 0.0F, 0.0F);

        PlayerProfile valid = new PlayerProfile(RaceId.SAIYAJIN);
        ProfileStore.write(p, valid);
        h.assertTrue(ProfileStore.read(p).state() == ProfileStore.State.VALID,
                "perfil inicial deveria ser valido");

        var persistent = p.getPersistentData().getCompound(ServerPlayer.PERSISTED_NBT_TAG);
        var profileTag = persistent.getCompound("dbu2_experimental_v1");
        profileTag.remove("mentalSkipped");

        ProfileStore.ReadResult damaged = ProfileStore.read(p);
        h.assertTrue(damaged.state() == ProfileStore.State.PROTECTED && damaged.profile() == null,
                "campo mentalSkipped ausente deveria proteger o perfil");

        boolean refused = false;
        try {
            ProfileStore.write(p, valid);
        } catch (IllegalStateException expected) {
            refused = true;
        }
        h.assertTrue(refused, "escrita deveria recusar sobrescrever perfil incompleto");
        h.assertTrue(!profileTag.contains("mentalSkipped"),
                "recusa nao pode reconstruir nem sobrescrever o dado original");
        h.succeed();
    }
}
