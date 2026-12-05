package com.arena.magicstorage.block;

import com.arena.magicstorage.Config;
import com.arena.magicstorage.blockentity.StorageHeartBlockEntity;
import com.arena.magicstorage.registry.ModItems;
import com.arena.magicstorage.storage.NetworkHelper;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class StorageHeartBlock extends Block implements EntityBlock {
   public static final MapCodec<StorageHeartBlock> CODEC = simpleCodec(StorageHeartBlock::new);

   public StorageHeartBlock(Properties var1) {
      super(var1);
   }

   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos var1, BlockState var2) {
      return new StorageHeartBlockEntity(var1, var2);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level var1, BlockState var2, BlockEntityType<T> var3) {
      return var1.isClientSide() ? null : (var0, var1x, var2x, var3x) -> {
         if (var3x instanceof StorageHeartBlockEntity var4) {
            StorageHeartBlockEntity.serverTick(var0, var1x, var2x, var4);
         }
      };
   }

   protected ItemInteractionResult useItemOn(ItemStack var1, BlockState var2, Level var3, BlockPos var4, Player var5, InteractionHand var6, BlockHitResult var7) {
      boolean var8 = var1.is((Item)ModItems.STORAGE_UPGRADE.get());
      boolean var9 = var1.is((Item)ModItems.MULTI_SMELT_UPGRADE.get());
      boolean var10 = var1.is((Item)ModItems.SMELT_SPEED_UPGRADE.get());
      boolean var19 = var1.is((Item)ModItems.MULTI_COOK_UPGRADE.get());
      if (!var8 && !var9 && !var10 && !var19) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      } else if (var3.isClientSide()) {
         return ItemInteractionResult.SUCCESS;
      } else if (!(var3.getBlockEntity(var4) instanceof StorageHeartBlockEntity var11)) {
         return ItemInteractionResult.FAIL;
      } else {
         if (var8) {
            int var17 = Config.upgradeSlots();
            int var18 = var11.addUpgrade(var17);
            if (!var5.getAbilities().instabuild) {
               var1.shrink(1);
            }

            var3.playSound(null, var4, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 0.8F);
            var5.displayClientMessage(
               Component.translatable("message.magicstorage.upgrade_applied", new Object[]{var17, var18}).withStyle(ChatFormatting.AQUA), true
            );
            NetworkHelper.refreshCapacity(var11);
            return ItemInteractionResult.CONSUME;
         } else if (var9) {
            int var13 = Math.max(0, Config.maxSmeltLanes() - 1);
            int var14 = var11.addMultiSmeltUpgrade(var13);
            if (var14 < 0) {
               var5.displayClientMessage(Component.translatable("message.magicstorage.upgrade_full").withStyle(ChatFormatting.RED), true);
               return ItemInteractionResult.CONSUME;
            }

            if (!var5.getAbilities().instabuild) {
               var1.shrink(1);
            }

            var3.playSound(null, var4, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.1F);
            var5.displayClientMessage(
               Component.translatable("message.magicstorage.multi_smelt_applied", new Object[]{var14, var14 + 1, Config.maxSmeltLanes()})
                  .withStyle(ChatFormatting.AQUA),
               true
            );
            return ItemInteractionResult.CONSUME;
         } else if (var19) {
            int var20 = Math.max(0, Config.maxSmeltTypes() - 1);
            int var21 = var11.addMultiCookUpgrade(var20);
            if (var21 < 0) {
               var5.displayClientMessage(Component.translatable("message.magicstorage.upgrade_full").withStyle(ChatFormatting.RED), true);
               return ItemInteractionResult.CONSUME;
            }

            if (!var5.getAbilities().instabuild) {
               var1.shrink(1);
            }

            var3.playSound(null, var4, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
            var5.displayClientMessage(
               Component.translatable("message.magicstorage.multi_cook_applied", new Object[]{var21, var21 + 1, Config.maxSmeltTypes()})
                  .withStyle(ChatFormatting.AQUA),
               true
            );
            return ItemInteractionResult.CONSUME;
         } else {
            int var12 = var11.addSmeltSpeedUpgrade(Config.maxSmeltSpeedLevels());
            if (var12 < 0) {
               var5.displayClientMessage(Component.translatable("message.magicstorage.upgrade_full").withStyle(ChatFormatting.RED), true);
               return ItemInteractionResult.CONSUME;
            }

            if (!var5.getAbilities().instabuild) {
               var1.shrink(1);
            }

            var3.playSound(null, var4, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.3F);
            var5.displayClientMessage(
               Component.translatable(
                     "message.magicstorage.smelt_speed_applied", new Object[]{var12, 100 + var12 * Config.smeltingSpeedPercent()}
                  )
                  .withStyle(ChatFormatting.AQUA),
               true
            );
            return ItemInteractionResult.CONSUME;
         }
      }
   }

   protected InteractionResult useWithoutItem(BlockState var1, Level var2, BlockPos var3, Player var4, BlockHitResult var5) {
      if (!var2.isClientSide() && var2.getBlockEntity(var3) instanceof StorageHeartBlockEntity var6) {
         NetworkHelper.Network var9 = NetworkHelper.find(var2, var3).orElse(null);
         int var8 = var9 == null ? 0 : var9.capacity();
         var6.getStorage().setCapacity(var8);
         var4.displayClientMessage(
            Component.translatable(
                  "message.magicstorage.heart_status", new Object[]{var6.getStorage().getTotalItemCount(), var8, var6.getStorage().getUsedSlots()}
               )
               .withStyle(ChatFormatting.LIGHT_PURPLE),
            false
         );
      }

      return InteractionResult.sidedSuccess(var2.isClientSide());
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4) {
      var3.add(Component.translatable("tooltip.magicstorage.storage_heart").withStyle(ChatFormatting.GRAY));
      var3.add(Component.translatable("tooltip.magicstorage.storage_heart.upgrade", new Object[]{Config.upgradeSlots()}).withStyle(ChatFormatting.DARK_GRAY));
      var3.add(
         Component.translatable(
               "tooltip.magicstorage.storage_heart.smelt_upgrades", new Object[]{Config.maxSmeltTypes(), Config.maxSmeltLanes(), Config.maxSmeltSpeedLevels()}
            )
            .withStyle(ChatFormatting.DARK_GRAY)
      );
   }

   protected void onRemove(BlockState var1, Level var2, BlockPos var3, BlockState var4, boolean var5) {
      if (!var1.is(var4.getBlock()) && !var2.isClientSide() && var2.getBlockEntity(var3) instanceof StorageHeartBlockEntity var6) {
         var6.dropContents();
      }

      if (!var1.is(var4.getBlock()) && !var2.isClientSide()) {
         // the heart was taken away, so it stops keeping its chunks loaded
         StorageHeartBlockEntity.setForced(var2, var3, false);
      }

      super.onRemove(var1, var2, var3, var4, var5);
   }
}
