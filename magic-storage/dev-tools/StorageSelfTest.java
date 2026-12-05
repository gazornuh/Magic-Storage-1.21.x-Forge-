package com.arena.magicstorage.storage;

import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class StorageSelfTest {

    static int failures = 0;

    static void check(String what, boolean ok) {
        System.out.println((ok ? "[ok]   " : "[FAIL] ") + what);
        if (!ok) {
            failures++;
        }
    }

    static int totalOf(StorageViewContainer view, ItemStack prototype) {
        int total = 0;
        for (int i = 0; i < view.getContainerSize(); i++) {
            ItemStack stack = view.getItem(i);
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, prototype)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        System.out.println("bootstrap done, items=" + BuiltInRegistries.ITEM.size());

        NetworkStorage s = new NetworkStorage();
        s.setCapacity(3);

        ItemStack diamonds = new ItemStack(Items.DIAMOND, 64);
        ItemStack rest = s.insert(diamonds, false);
        check("insert full stack into empty storage", rest.isEmpty());
        check("used slots == 1", s.getUsedSlots() == 1);
        check("count == 64", s.count(diamonds) == 64);

        rest = s.insert(new ItemStack(Items.DIAMOND, 20), false);
        check("second insert merges into new stack", rest.isEmpty() && s.getUsedSlots() == 2);
        check("total diamonds == 84", s.count(diamonds) == 84);

        rest = s.insert(new ItemStack(Items.DIAMOND, 100), false);
        check("fills the remaining free slot", rest.isEmpty() && s.getUsedSlots() == 3 && s.count(diamonds) == 184);

        rest = s.insert(new ItemStack(Items.STONE, 5), false);
        check("full storage rejects new type", rest.getCount() == 5);

        ItemStack taken = s.extract(diamonds, 10);
        check("extract 10 diamonds", taken.getCount() == 10 && s.count(diamonds) == 174);

        ItemStack partial = s.extract(diamonds, 100);
        check("extract across stacks", partial.getCount() == 100 && s.count(diamonds) == 74);

        ItemStack all = s.extract(diamonds, 1000);
        check("extract everything", all.getCount() == 74 && s.count(diamonds) == 0 && s.getUsedSlots() == 0);

        s = new NetworkStorage();
        s.setCapacity(1);
        ItemStack sim = s.insert(new ItemStack(Items.IRON_INGOT, 64), true);
        check("simulate does not modify", sim.isEmpty() && s.getUsedSlots() == 0 && s.isEmpty());

        check("query by name", StorageViewContainer.matches(new ItemStack(Items.DIAMOND_SWORD), "diamond"));
        check("query by id", StorageViewContainer.matches(new ItemStack(Items.OAK_LOG), "oak_log"));
        check("query by mod", StorageViewContainer.matches(new ItemStack(Items.OAK_LOG), "@minecraft"));
        check("query mismatch", !StorageViewContainer.matches(new ItemStack(Items.OAK_LOG), "diamond"));

        s = new NetworkStorage();
        s.setCapacity(100);
        for (int i = 0; i < 20; i++) {
            s.insert(new ItemStack(BuiltInRegistries.ITEM.byId(i + 1), 1), false);
        }
        StorageViewContainer view = new StorageViewContainer(2, s, null);
        view.refresh();
        check("view has 20 matched", view.getMatchedStacks() == 20);
        check("view pages == 2", view.getTotalPages() == 2);
        check("page 0 slot 0 filled", !view.getItem(0).isEmpty());
        view.setPage(1);
        view.refresh();
        check("page 1 has 2 items", !view.getItem(0).isEmpty() && !view.getItem(1).isEmpty() && view.getItem(2).isEmpty());

        // zero capacity behaves like a locked storage
        NetworkStorage locked = new NetworkStorage();
        locked.setCapacity(0);
        check("zero capacity rejects everything",
                locked.insert(new ItemStack(Items.STONE, 1), false).getCount() == 1 && locked.isEmpty());

        // extractFromSlot (used by the item handler) keeps indices stable
        NetworkStorage indexed = new NetworkStorage();
        indexed.setCapacity(10);
        indexed.insert(new ItemStack(Items.STONE, 32), false);
        indexed.insert(new ItemStack(Items.DIRT, 5), false);
        ItemStack fromSlot = indexed.extractFromSlot(0, 10);
        check("extractFromSlot takes from the given slot",
                fromSlot.getItem() == Items.STONE && fromSlot.getCount() == 10 && indexed.getStackInSlot(0).getCount() == 22);

        // view container: taking items out must also update the visible page
        NetworkStorage backing = new NetworkStorage();
        backing.setCapacity(64);
        backing.insert(new ItemStack(Items.DIAMOND, 30), false);
        StorageViewContainer v = new StorageViewContainer(1, backing, null);
        v.refresh();
        ItemStack removedFromView = v.extractStack(0, 30);
        check("view extract returns items", removedFromView.getCount() == 30);
        check("view slot cleared", v.getItem(0).isEmpty());
        check("network emptied too", backing.count(new ItemStack(Items.DIAMOND)) == 0);
        ItemStack deposited = v.insertIntoNetwork(new ItemStack(Items.EMERALD, 3));
        check("view insert into network", deposited.isEmpty() && backing.count(new ItemStack(Items.EMERALD)) == 3);

        // page clamping
        NetworkStorage wide = new NetworkStorage();
        wide.setCapacity(256);
        for (int i = 0; i < 30; i++) {
            wide.insert(new ItemStack(BuiltInRegistries.ITEM.byId(i + 1), 1), false);
        }
        StorageViewContainer paged = new StorageViewContainer(1, wide, null);
        paged.setPage(99);
        paged.refresh();
        check("page clamped to last page", paged.getPage() == 3 && paged.getTotalPages() == 4);

        // nbt round trip
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        net.minecraft.core.RegistryAccess access =
                net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        wide.save(access, tag);
        NetworkStorage loaded = new NetworkStorage();
        loaded.load(access, tag);
        check("nbt round trip",
                loaded.getCapacity() == 256 && loaded.getUsedSlots() == wide.getUsedSlots()
                        && loaded.count(new ItemStack(BuiltInRegistries.ITEM.byId(1))) == 1);

        // fuel helpers used by the smelting station
        check("coal is fuel", net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
                .isFuel(new ItemStack(Items.COAL)));
        check("stone is not fuel", !net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
                .isFuel(new ItemStack(Items.STONE)));
        Integer coalBurn = net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.getFuel()
                .get(Items.COAL);
        check("coal burns for 1600 ticks", coalBurn != null && coalBurn == 1600);
        check("tag stream is safe", new ItemStack(Items.OAK_LOG).getTags().count() >= 0);

        // ---- merged view (one slot per item type with the total amount)
        NetworkStorage mergeNet = new NetworkStorage();
        mergeNet.setCapacity(64);
        mergeNet.insert(new ItemStack(Items.DIAMOND, 192), false);
        StorageViewContainer plainView = new StorageViewContainer(2, mergeNet, null);
        plainView.refresh();
        check("unmerged shows 3 stacks", plainView.getMatchedStacks() == 3 && plainView.getItem(0).getCount() == 64);
        plainView.setMerged(true);
        plainView.refresh();
        check("merged shows 1 entry", plainView.getMatchedStacks() == 1);
        check("merged count is 192", plainView.getItem(0).getCount() == 192);
        ItemStack clickTake = plainView.removeItem(0, plainView.getItem(0).getCount());
        check("single click only takes one stack", clickTake.getCount() == 64);
        check("merged view keeps the rest", plainView.getItem(0).getCount() == 128);
        ItemStack mergedAll = plainView.removeItem(0, plainView.getItem(0).getCount());
        check("second click takes another stack", mergedAll.getCount() == 64);
        check("merged view counts down", plainView.getItem(0).getCount() == 64);
        ItemStack lastTake = plainView.removeItem(0, plainView.getItem(0).getCount());
        check("network is empty again", lastTake.getCount() == 64 && mergeNet.getUsedSlots() == 0);
        check("merged view slot cleared", plainView.getItem(0).isEmpty());
        plainView.refresh();
        check("merged view empty after refresh", plainView.getMatchedStacks() == 0 && plainView.getItem(0).isEmpty());

        // merged view must not lose items with different components or types
        NetworkStorage mixedNet = new NetworkStorage();
        mixedNet.setCapacity(64);
        mixedNet.insert(new ItemStack(Items.DIAMOND, 70), false);
        mixedNet.insert(new ItemStack(Items.EMERALD, 5), false);
        StorageViewContainer mixedView = new StorageViewContainer(2, mixedNet, null);
        mixedView.setMerged(true);
        mixedView.refresh();
        check("merged keeps two types", mixedView.getMatchedStacks() == 2);
        check("merged total of diamonds", totalOf(mixedView, new ItemStack(Items.DIAMOND)) == 70);
        check("merged total of emeralds", totalOf(mixedView, new ItemStack(Items.EMERALD)) == 5);

        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " FAILURES");
        System.exit(failures == 0 ? 0 : 1);
    }
}
