package br.tonymansao;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

public class Missao {
    private static final String MARCA = "tony_item";
    private static final int[][] ESMERALDAS = {{-16, 23}, {16, 8}, {-9, 27}, {9, 34}, {0, 37}};
    private static final int[][] CHAVES = {{-16, 3}, {10, 27}, {-6, 37}};

    static void tick(ServerLevel m, TonyEntity tony, BlockPos porao) {
        CompoundTag d = tony.getPersistentData();
        if (d.getBoolean("acabou")) return;
        BlockPos o = porao.offset(-5, 7, -33);
        if (!d.getBoolean("iniciado")) {
            limpar(m, o);
            soltar(m, o, Items.EMERALD, ESMERALDAS);
            d.putBoolean("iniciado", true);
            falar(m, "FALA! Ache minhas 5 esmeraldas. E nunca entre no porão.");
        }
        if (tony.fase() == 2 && !d.getBoolean("caca")) {
            limpar(m, o);
            d.putBoolean("caca", true);
            d.putInt("achados", 0);
            portao(m, o, true);
            soltar(m, o, Items.TRIPWIRE_HOOK, CHAVES);
            falar(m, "O portão tá trancado. Boa sorte achando as 3 chaves!");
        }
        boolean caca = d.getBoolean("caca");
        int total = caca ? 3 : 5;
        for (ItemEntity item : itens(m, o)) {
            Player p = m.getNearestPlayer(item.getX(), item.getY(), item.getZ(), 1.8, false);
            if (p == null) continue;
            item.discard();
            int n = d.getInt("achados") + 1;
            d.putInt("achados", n);
            p.displayClientMessage(Component.literal((caca ? "Chaves: " : "Esmeraldas: ") + n + "/" + total), true);
            p.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1F, 1F);
            if (!caca && n == total) falar(m, "Parabéns... Ouviu esses passos? NÃO vai no porão.");
            if (caca && n == total) {
                d.putBoolean("aberto", true);
                portao(m, o, false);
                titulo(m, "O PORTÃO ABRIU!");
            }
        }
        if (!d.getBoolean("aberto")) return;
        for (ServerPlayer p : m.players()) {
            if (p.isSpectator() || p.getZ() > o.getZ() - 1 || p.blockPosition().distSqr(o) > 400) continue;
            d.putBoolean("acabou", true);
            portao(m, o, true);
            tony.voltarHumano();
            tony.setTarget(null);
            tony.setNoAi(true);
            tony.moveTo(o.getX() + 0.5, o.getY() + 5, o.getZ() + 23.5, 180F, 0F);
            tony.setYHeadRot(180F);
            titulo(m, "FIM?");
            falar(m, "Obrigado por participar do desafio! Poucos conseguem sair...");
            return;
        }
    }

    private static java.util.List<ItemEntity> itens(ServerLevel m, BlockPos o) {
        AABB area = new AABB(o.getX() - 18, o.getY() - 8, o.getZ(), o.getX() + 19, o.getY() + 12, o.getZ() + 39);
        return m.getEntitiesOfClass(ItemEntity.class, area, i -> i.getTags().contains(MARCA));
    }

    private static void limpar(ServerLevel m, BlockPos o) {
        itens(m, o).forEach(ItemEntity::discard);
    }

    private static void soltar(ServerLevel m, BlockPos o, Item tipo, int[][] lugares) {
        for (int[] l : lugares) {
            ItemEntity i = new ItemEntity(m, o.getX() + l[0] + 0.5, o.getY() + 0.5, o.getZ() + l[1] + 0.5, new ItemStack(tipo), 0, 0, 0);
            i.setNeverPickUp();
            i.setUnlimitedLifetime();
            i.setGlowingTag(true);
            i.addTag(MARCA);
            m.addFreshEntity(i);
        }
    }

    private static void portao(ServerLevel m, BlockPos o, boolean fechado) {
        BlockState estado = fechado ? Blocks.IRON_BARS.defaultBlockState()
            .setValue(BlockStateProperties.EAST, true).setValue(BlockStateProperties.WEST, true) : Blocks.AIR.defaultBlockState();
        for (int x = -2; x <= 2; x++)
            for (int y = 0; y <= 3; y++) m.setBlock(o.offset(x, y, 0), estado, 3);
    }

    private static void falar(ServerLevel m, String texto) {
        for (ServerPlayer p : m.players())
            p.sendSystemMessage(Component.literal("<Tony Mansão> " + texto).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    private static void titulo(ServerLevel m, String texto) {
        for (ServerPlayer p : m.players())
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(texto).withStyle(ChatFormatting.DARK_RED)));
    }
}
