package com.example.chronofeather;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.Set;

public class ChronoFeatherItem extends Item {
    private static final String TAG_X = "SavedX";
    private static final String TAG_Y = "SavedY";
    private static final String TAG_Z = "SavedZ";
    private static final String TAG_DIM = "SavedDim";
    private static final int COOLDOWN_TICKS = 20 * 15; // 15 секунд

    public ChronoFeatherItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        ServerPlayer serverPlayer = (ServerPlayer) player;

        // Shift + ПКМ: сохранить точку
        if (player.isShiftKeyDown()) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                tag.putDouble(TAG_X, player.getX());
                tag.putDouble(TAG_Y, player.getY());
                tag.putDouble(TAG_Z, player.getZ());
                tag.putString(TAG_DIM, level.dimension().identifier().toString());
            });

            serverLevel.sendParticles(ParticleTypes.ENCHANT,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    25, 0.4, 0.6, 0.4, 0.1);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);

            serverPlayer.displayClientMessage(
                    Component.translatable("message.chronofeather.saved"), true);
            return InteractionResult.SUCCESS_SERVER;
        }

        // Обычный ПКМ: вернуться в точку
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null || !customData.copyTag().contains(TAG_X)) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.chronofeather.no_point"), true);
            return InteractionResult.FAIL;
        }

        CompoundTag tag = customData.copyTag();
        String savedDim = tag.getStringOr(TAG_DIM, "");
        String currentDim = level.dimension().identifier().toString();

        if (!savedDim.equals(currentDim)) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.chronofeather.wrong_dimension"), true);
            return InteractionResult.FAIL;
        }

        double targetX = tag.getDoubleOr(TAG_X, player.getX());
        double targetY = tag.getDoubleOr(TAG_Y, player.getY());
        double targetZ = tag.getDoubleOr(TAG_Z, player.getZ());

        // Частицы в старой точке
        serverLevel.sendParticles(ParticleTypes.PORTAL,
                player.getX(), player.getY() + 1.0, player.getZ(),
                30, 0.4, 0.6, 0.4, 0.2);

        // Телепортация и сброс урона от падения
        serverPlayer.teleportTo(serverLevel, targetX, targetY, targetZ,
                Set.of(), player.getYRot(), player.getXRot(), false);
        serverPlayer.resetFallDistance();

        // Частицы и звук в новой точке
        serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                targetX, targetY + 1.0, targetZ,
                35, 0.4, 0.6, 0.4, 0.15);
        serverLevel.playSound(null, player.blockPosition(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.3F);

        // Перезарядка 15 секунд
        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);

        serverPlayer.displayClientMessage(
                Component.translatable("message.chronofeather.returned"), true);
        return InteractionResult.SUCCESS_SERVER;
    }
}
