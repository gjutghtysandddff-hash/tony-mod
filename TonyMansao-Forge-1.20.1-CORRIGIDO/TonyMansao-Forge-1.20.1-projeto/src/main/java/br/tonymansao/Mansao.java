package br.tonymansao;

import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class Mansao {
    private static ServerLevel mundo;
    private static BlockPos o;

    private static void caixa(int x1, int y1, int z1, int x2, int y2, int z2, BlockState estado) {
        for (BlockPos p : BlockPos.betweenClosed(o.offset(x1, y1, z1), o.offset(x2, y2, z2))) mundo.setBlock(p, estado, 2);
    }
    private static void caixa(int x1, int y1, int z1, int x2, int y2, int z2, Block b) {
        caixa(x1, y1, z1, x2, y2, z2, b.defaultBlockState());
    }

    private static void palmeira(int x, int z) {
        BlockState folha = Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
        caixa(x, 0, z, x, 6, z, Blocks.JUNGLE_LOG);
        caixa(x - 2, 7, z, x + 2, 7, z, folha);
        caixa(x, 7, z - 2, x, 7, z + 2, folha);
        caixa(x, 8, z, x, 8, z, folha);
        for (int d : new int[]{-3, 3}) {
            caixa(x + d, 6, z, x + d, 6, z, folha);
            caixa(x, 6, z + d, x, 6, z + d, folha);
        }
    }

    private static double lago(int x, int z) {
        double a = Math.pow((x + 3) / 10.0, 2) + Math.pow((z - 12) / 7.0, 2);
        double b = (Math.pow(x - 6, 2) + Math.pow(z - 15, 2)) / 30.0;
        return Math.min(a, b);
    }

    public static void construir(ServerPlayer jogador) {
        mundo = jogador.serverLevel();
        o = jogador.blockPosition().offset(0, 0, 4);
        caixa(-18, 0, 0, 18, 14, 38, Blocks.AIR);
        caixa(-18, -1, 0, 18, -1, 38, Blocks.GRASS_BLOCK);
        // muro branco
        caixa(-18, 0, 0, 18, 3, 0, Blocks.WHITE_CONCRETE);
        caixa(-18, 0, 38, 18, 3, 38, Blocks.WHITE_CONCRETE);
        caixa(-18, 0, 0, -18, 3, 38, Blocks.WHITE_CONCRETE);
        caixa(18, 0, 0, 18, 3, 38, Blocks.WHITE_CONCRETE);
        caixa(-2, 0, 0, 2, 3, 0, Blocks.AIR);
        // piscina curva com borda
        for (int x = -16; x <= 14; x++)
            for (int z = 3; z <= 22; z++) {
                double d = lago(x, z);
                if (d <= 1) {
                    caixa(x, -2, z, x, -2, z, Blocks.LIGHT_BLUE_CONCRETE);
                    caixa(x, -1, z, x, -1, z, Blocks.WATER);
                } else if (d <= 1.4) caixa(x, -1, z, x, -1, z, Blocks.SMOOTH_RED_SANDSTONE);
            }
        for (int z : new int[]{5, 12, 19, 30}) { palmeira(-15, z); palmeira(15, z); }
        // porão
        caixa(-8, -8, 25, 8, -2, 36, Blocks.DEEPSLATE_BRICKS);
        caixa(-7, -7, 26, 7, -3, 35, Blocks.AIR);
        // casa de dois andares
        caixa(-12, -1, 24, 12, 9, 36, Blocks.WHITE_CONCRETE);
        caixa(-11, 0, 25, 11, 3, 35, Blocks.AIR);
        caixa(-11, 5, 25, 11, 8, 35, Blocks.AIR);
        caixa(-11, 4, 25, 11, 4, 35, Blocks.SMOOTH_QUARTZ);
        caixa(-11, -1, 25, 11, -1, 35, Blocks.DARK_OAK_PLANKS);
        for (int[] j : new int[][]{{-10, -7}, {-5, -3}, {3, 5}, {7, 10}}) {
            caixa(j[0], 1, 24, j[1], 2, 24, Blocks.LIGHT_BLUE_STAINED_GLASS);
            caixa(j[0], 6, 24, j[1], 7, 24, Blocks.LIGHT_BLUE_STAINED_GLASS);
        }
        caixa(-1, 0, 24, 1, 3, 24, Blocks.AIR);
        // telhado de telha
        for (int i = 0; i < 4; i++) caixa(-13 + 2 * i, 9 + i, 23 + i, 13 - 2 * i, 9 + i, 37 - i, Blocks.ORANGE_TERRACOTTA);
        // varanda e colunas
        caixa(-6, 4, 22, 6, 4, 23, Blocks.SMOOTH_QUARTZ);
        caixa(-6, 5, 22, 6, 5, 22, Blocks.IRON_BARS.defaultBlockState()
            .setValue(BlockStateProperties.EAST, true).setValue(BlockStateProperties.WEST, true));
        caixa(-6, 0, 22, -6, 3, 22, Blocks.QUARTZ_PILLAR);
        caixa(6, 0, 22, 6, 3, 22, Blocks.QUARTZ_PILLAR);
        for (int x : new int[]{-8, 0, 8}) caixa(x, 4, 30, x, 4, 30, Blocks.SEA_LANTERN);
        // escada do porão
        BlockState escada = Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
        for (int i = 0; i < 7; i++) {
            int z = 26 + i;
            if (i < 6) caixa(5, -7, z, 6, -2 - i, z, Blocks.DEEPSLATE_BRICKS);
            if (i > 0) caixa(5, -i, z, 6, -1, z, Blocks.AIR);
            caixa(5, -1 - i, z, 6, -1 - i, z, escada);
        }
        caixa(-6, -6, 35, 0, -5, 35, Blocks.BLACK_STAINED_GLASS);
        caixa(-7, -7, 26, -7, -7, 26, Blocks.SOUL_LANTERN);
        caixa(3, -7, 35, 3, -7, 35, Blocks.SOUL_LANTERN);

        TonyEntity tony = TonyMod.TONY.get().create(mundo);
        if (tony == null) return;
        tony.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 2.5, 180F, 0F);
        tony.setPorao(o.offset(5, -7, 33));
        mundo.addFreshEntity(tony);
    }
}
