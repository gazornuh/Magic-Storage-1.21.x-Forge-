package com.arena.magicstorage.block;

import com.arena.magicstorage.blockentity.SmeltingAccessBlockEntity;
import com.arena.magicstorage.menu.SmeltingAccessMenu;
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
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class SmeltingAccessBlock extends Block implements EntityBlock {
   public static final MapCodec<SmeltingAccessBlock> CODEC = simpleCodec(SmeltingAccessBlock::new);

   public SmeltingAccessBlock(Properties var1) {
      super(var1);
   }

   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos var1, BlockState var2) {
      return new SmeltingAccessBlockEntity(var1, var2);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level var1, BlockState var2, BlockEntityType<T> var3) {
      return var1.isClientSide() ? null : (var0, var1x, var2x, var3x) -> {
         if (var3x instanceof SmeltingAccessBlockEntity var4) {
            SmeltingAccessBlockEntity.serverTick(var0, var1x, var2x, var4);
         }
      };
   }

   protected InteractionResult useWithoutItem(BlockState var1, Level var2, BlockPos var3, Player var4, BlockHitResult var5) {
      if (var2.isClientSide()) {
         return InteractionResult.SUCCESS;
      } else {
         NetworkHelper.find(var2, var3).ifPresentOrElse(var2x -> {
            var2x.heart().getStorage().setCapacity(var2x.capacity());
            SmeltingAccessMenu.open(var4, var3, var2x);
         }, () -> var4.displayClientMessage(Component.translatable("message.magicstorage.no_network").withStyle(ChatFormatting.RED), true));
         return InteractionResult.CONSUME;
      }
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4) {
      var3.add(Component.translatable("tooltip.magicstorage.smelting_access").withStyle(ChatFormatting.GRAY));
      var3.add(Component.translatable("tooltip.magicstorage.smelting_access.fuel").withStyle(ChatFormatting.DARK_GRAY));
   }

   protected void onRemove(BlockState var1, Level var2, BlockPos var3, BlockState var4, boolean var5) {
      if (!var1.is(var4.getBlock()) && !var2.isClientSide() && var2.getBlockEntity(var3) instanceof SmeltingAccessBlockEntity var6) {
         var6.dropContents();
      }

      super.onRemove(var1, var2, var3, var4, var5);
   }
}
