package com.arena.magicstorage.item;

import com.arena.magicstorage.block.StorageHeartBlock;
import com.arena.magicstorage.blockentity.StorageHeartBlockEntity;
import com.arena.magicstorage.menu.StorageAccessMenu;
import com.arena.magicstorage.registry.ModDataComponents;
import com.arena.magicstorage.storage.NetworkHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RemoteAccessItem extends Item {
   public RemoteAccessItem(Properties var1) {
      super(var1);
   }

   public InteractionResult useOn(UseOnContext var1) {
      Player var2 = var1.getPlayer();
      if (var2 != null && var2.isShiftKeyDown()) {
         Level var3 = var1.getLevel();
         BlockPos var4 = var1.getClickedPos();
         BlockState var5 = var3.getBlockState(var4);
         if (!(var5.getBlock() instanceof StorageHeartBlock)) {
            return InteractionResult.PASS;
         } else {
            if (!var3.isClientSide()) {
               ItemStack var6 = var1.getItemInHand();
               var6.set(ModDataComponents.LINKED_POS.get(), GlobalPos.of(var3.dimension(), var4));
               var3.playSound(null, var4, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.4F);
               var2.displayClientMessage(
                  Component.translatable("message.magicstorage.remote_bound", new Object[]{var4.getX(), var4.getY(), var4.getZ()})
                     .withStyle(ChatFormatting.LIGHT_PURPLE),
                  true
               );
            }

            return InteractionResult.sidedSuccess(var3.isClientSide());
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   public InteractionResultHolder<ItemStack> use(Level var1, Player var2, InteractionHand var3) {
      ItemStack var4 = var2.getItemInHand(var3);
      GlobalPos var5 = (GlobalPos)var4.get(ModDataComponents.LINKED_POS.get());
      if (var5 == null) {
         if (!var1.isClientSide()) {
            var2.displayClientMessage(Component.translatable("message.magicstorage.remote_unbound").withStyle(ChatFormatting.GRAY), true);
         }

         return InteractionResultHolder.pass(var4);
      } else {
         if (!var1.isClientSide()) {
            if (!var5.dimension().equals(var1.dimension())) {
               var2.displayClientMessage(Component.translatable("message.magicstorage.remote_wrong_dimension").withStyle(ChatFormatting.RED), true);
               return InteractionResultHolder.fail(var4);
            }

            BlockPos var6 = var5.pos();
            if (!var1.isLoaded(var6) || !(var1.getBlockEntity(var6) instanceof StorageHeartBlockEntity var7)) {
               var2.displayClientMessage(Component.translatable("message.magicstorage.remote_missing").withStyle(ChatFormatting.RED), true);
               return InteractionResultHolder.fail(var4);
            }

            NetworkHelper.find(var1, var6).ifPresentOrElse(var1x -> {
               var1x.heart().getStorage().setCapacity(var1x.capacity());
               StorageAccessMenu.open(var2, null, var1x);
            }, () -> var2.displayClientMessage(Component.translatable("message.magicstorage.no_network").withStyle(ChatFormatting.RED), true));
         }

         return InteractionResultHolder.sidedSuccess(var4, var1.isClientSide());
      }
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4) {
      GlobalPos var5 = (GlobalPos)var1.get(ModDataComponents.LINKED_POS.get());
      if (var5 == null) {
         var3.add(Component.translatable("tooltip.magicstorage.remote_access.unbound").withStyle(ChatFormatting.GRAY));
      } else {
         BlockPos var6 = var5.pos();
         var3.add(
            Component.translatable("tooltip.magicstorage.remote_access.bound", new Object[]{var6.getX(), var6.getY(), var6.getZ()})
               .withStyle(ChatFormatting.AQUA)
         );
      }

      var3.add(Component.translatable("tooltip.magicstorage.remote_access.hint").withStyle(ChatFormatting.DARK_GRAY));
   }
}
