package com.nscarab.more_enchants.mixin;

import com.nscarab.more_enchants.NscarabMoreEnchants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 方块破坏注入
 * 拦截玩家挖掘煤矿石/深层煤矿石/煤炭块的行为，根据压力附魔等级概率掉落钻石
 */
@Mixin(Block.class)
public class BlockPlayerDestroyMixin {

    /**
     * 在玩家破坏方块时注入
     * 检查工具是否附有压力附魔，若是煤矿相关方块则概率替换掉落为钻石
     */
    @Inject(method = "playerDestroy", at = @At("HEAD"), cancellable = true)
    private void onPlayerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool, CallbackInfo ci) {
        if (level.isClientSide() || player.isCreative()) return;

        var enchantmentRegistry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var enchantmentHolder = enchantmentRegistry.get(NscarabMoreEnchants.PRESSURE_ENCHANTMENT_KEY);
        if (enchantmentHolder.isEmpty()) return;

        int enchantLevel = EnchantmentHelper.getItemEnchantmentLevel(enchantmentHolder.get(), tool);
        if (enchantLevel <= 0) return;

        boolean isCoalOre = state.is(Blocks.COAL_ORE) || state.is(Blocks.DEEPSLATE_COAL_ORE);
        boolean isCoalBlock = state.is(Blocks.COAL_BLOCK);

        if (!isCoalOre && !isCoalBlock) return;

        double probability = enchantLevel * 0.10;
        if (isCoalBlock) {
            probability *= 2;
        }

        if (level.random.nextDouble() < probability) {
            ci.cancel();

            player.awardStat(net.minecraft.stats.Stats.BLOCK_MINED.get(state.getBlock()));
            player.causeFoodExhaustion(0.005F);

            Block.popResource(level, pos, new ItemStack(Items.DIAMOND, 1));
        }
    }
}