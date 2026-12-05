package com.arena.magicstorage.block;

import com.arena.magicstorage.Config;
import com.arena.magicstorage.storage.NetworkHelper;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class StorageUnitBlock extends Block {
   public static final MapCodec<StorageUnitBlock> CODEC = simpleCodec(StorageUnitBlock::new);

   public StorageUnitBlock(Properties var1) {
      super(var1);
   }

   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4) {
      var3.add(Component.translatable("tooltip.magicstorage.storage_unit", new Object[]{Config.slotsPerUnit()}).withStyle(ChatFormatting.GRAY));
   }

   protected InteractionResult useWithoutItem(BlockState var1, Level var2, BlockPos var3, Player var4, BlockHitResult var5) {
      if (!var2.isClientSide()) {
         NetworkHelper.find(var2, var3)
            .ifPresentOrElse(
               var1x -> var4.displayClientMessage(
                     Component.translatable(
                           "message.magicstorage.unit_status", new Object[]{var1x.heart().getStorage().getTotalItemCount(), var1x.capacity(), var1x.parts()}
                        )
                        .withStyle(ChatFormatting.AQUA),
                     true
                  ),
               () -> var4.displayClientMessage(Component.translatable("message.magicstorage.no_heart").withStyle(ChatFormatting.RED), true)
            );
      }

      return InteractionResult.sidedSuccess(var2.isClientSide());
   }
}
