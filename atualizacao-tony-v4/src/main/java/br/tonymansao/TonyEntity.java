package br.tonymansao;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TonyEntity extends Monster {
    // 0 = humano, 1 = transformando, 2 = monstro
    private static final EntityDataAccessor<Integer> FASE = SynchedEntityData.defineId(TonyEntity.class, EntityDataSerializers.INT);
    private int tempo;
    private int conversa;
    private BlockPos porao;

    public TonyEntity(EntityType<? extends TonyEntity> tipo, Level level) {
        super(tipo, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 200).add(Attributes.MOVEMENT_SPEED, 0.28)
            .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true) {
            @Override public boolean canUse() { return fase() == 2 && super.canUse(); }
        });
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16F, 1F));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<Player>(this, Player.class, false) {
            @Override public boolean canUse() { return fase() == 2 && super.canUse(); }
        });
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(FASE, 0);
    }

    public int fase() { return entityData.get(FASE); }
    private void setFase(int f) { entityData.set(FASE, f); tempo = 0; }
    public void setPorao(BlockPos p) { porao = p; }
    void voltarHumano() { setFase(0); }

    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
        if (FASE.equals(chave)) refreshDimensions();
        super.onSyncedDataUpdated(chave);
    }

    @Override public EntityDimensions getDimensions(Pose pose) {
        return fase() == 2 ? EntityDimensions.fixed(0.9F, 2.9F) : super.getDimensions(pose);
    }

    private void falar(Player p, String texto) {
        p.sendSystemMessage(Component.literal("<Tony Mansão> " + texto).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Override protected InteractionResult mobInteract(Player p, InteractionHand mao) {
        if (fase() != 0 || mao != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level().isClientSide) {
            String[] falas = {"FINALMENTE! Achei que você não vinha.", "Só tem uma regra: nunca entre no porão.", "Por que você tá me olhando assim?"};
            falar(p, falas[Math.min(conversa++, 2)]);
            if (conversa >= 3) transformar();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override public boolean hurt(DamageSource fonte, float dano) {
        if (fonte.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(fonte, dano);
        if (fase() == 0 && fonte.getEntity() instanceof Player) transformar();
        return fase() == 2 && super.hurt(fonte, dano);
    }

    private void transformar() {
        if (fase() != 0 || level().isClientSide || getPersistentData().getBoolean("acabou")) return;
        setFase(1);
        getNavigation().stop();
        playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 2F, 0.6F);
        for (Player p : level().players()) if (p.distanceToSqr(this) < 1024) falar(p, "EU AVISEI PRA VOCÊ NÃO ENTRAR!");
    }

    @Override public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel mundo)) return;
        if (porao != null) Missao.tick(mundo, this, porao);
        if (fase() == 0 && porao != null && !getPersistentData().getBoolean("acabou") && mundo.getNearestPlayer(porao.getX() + 0.5, porao.getY(), porao.getZ() + 0.5, 4, false) != null) {
            teleportTo(porao.getX() - 8.5, porao.getY(), porao.getZ() + 0.5);
            transformar();
        }
        if (fase() == 1) {
            mundo.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 8, 0.4, 0.8, 0.4, 0.02);
            if (++tempo >= 60) {
                setFase(2);
                playSound(SoundEvents.WARDEN_ROAR, 3F, 0.7F);
                for (ServerPlayer p : mundo.players())
                    if (p.distanceToSqr(this) < 1024)
                        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("CORRA!").withStyle(ChatFormatting.DARK_RED)));
            }
        } else if (fase() == 2) {
            tempo++;
            if (tempo % 30 == 0) {
                playSound(SoundEvents.WARDEN_HEARTBEAT, 3F, 1F);
                for (ServerPlayer p : mundo.players())
                    if (p.distanceToSqr(this) < 100) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
            }
            // se o jogador fugir pra longe, ele aparece atrás
            if (tempo % 200 == 0 && getTarget() != null && distanceToSqr(getTarget()) > 400) {
                Vec3 atras = getTarget().position().subtract(getTarget().getLookAngle().multiply(6, 0, 6));
                if (randomTeleport(atras.x, atras.y, atras.z, true)) playSound(SoundEvents.ENDERMAN_TELEPORT, 2F, 0.5F);
            }
        }
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fase", fase());
        if (porao != null) tag.putLong("Porao", porao.asLong());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setFase(tag.getInt("Fase"));
        if (tag.contains("Porao")) porao = BlockPos.of(tag.getLong("Porao"));
    }
}
