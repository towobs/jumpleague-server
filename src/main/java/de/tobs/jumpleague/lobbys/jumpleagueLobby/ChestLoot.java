package de.tobs.jumpleague.lobbys.jumpleagueLobby;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ChestLoot {

    private static Integer[] slotsa = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26};
    private static List<Integer> slots;

    private static int wSwordLimit;
    private static int sSwordLimit;
    private static int bowLimit;
    private static int tntLimit;
    private static int webLimit;
    private static int arrowLimit;
    private static int cakeLimit;
    private static int steakLimit;
    private static int enchLimit;
    private static int craftingLimit;
    private static int ghelmLimit;
    private static int gchestLimit;
    private static int ghoseLimit;
    private static int gbootsLimit;
    private static int chelmLimit;
    private static int cchestLimit;
    private static int choseLimit;
    private static int cbootsLimit;
    private static int ihelmLimit;
    private static int ichestLimit;
    private static int ihoseLimit;
    private static int ibootsLimit;


    public static Inventory[][] getChests(int easy, int medium, int hard, int ultra, int spielerAnzahl) {
        int modulAnzahl = easy + medium + hard + ultra;
        Inventory[][] lootchests = new Inventory[spielerAnzahl][modulAnzahl];
        slots = new ArrayList<>();
        Collections.addAll(slots, slotsa);
        for (int i = 0; i < spielerAnzahl; i++) {
            wSwordLimit = 1;
            sSwordLimit = 2;
            bowLimit = 2;
            tntLimit = 10;
            webLimit = 10;
            arrowLimit = 10;
            cakeLimit = 2;
            steakLimit = 10;
            enchLimit = 2;
            craftingLimit = 2;
            ghelmLimit = 2;
            gchestLimit = 2;
            ghoseLimit = 2;
            gbootsLimit = 2;
            chelmLimit = 2;
            cchestLimit = 2;
            choseLimit = 2;
            cbootsLimit = 2;
            ihelmLimit = 2;
            ichestLimit = 2;
            ihoseLimit = 2;
            ibootsLimit = 2;

            for (int j = 0; j < modulAnzahl; j++) {

                if (j < easy) {
                    lootchests[i][j] = getEasyInv(j + 1);
                } else if (j < easy + medium) {
                    lootchests[i][j] = getMediumInv(j + 1);
                } else if (j < easy + medium + hard) {
                    lootchests[i][j] = getHardInv(j + 1);
                } else {
                    lootchests[i][j] = getUltraInv(j + 1);
                }
            }
        }
        return lootchests;
    }

    private static List<ItemStack> getEasyItems() {
        List<ItemStack> items = new ArrayList<>();

        ItemStack enchBottle = new ItemStack(Material.EXP_BOTTLE, 1);
        ItemStack steaks = new ItemStack(Material.COOKED_BEEF, 2);
        ItemStack arrows = new ItemStack(Material.ARROW, 2);
        ItemStack stick = new ItemStack(Material.STICK, 1);
        ItemStack flint = new ItemStack(Material.FLINT, 1);
        ItemStack gHelm = unbreakable(Material.GOLD_HELMET, 1);
        ItemStack gChest = unbreakable(Material.GOLD_CHESTPLATE, 1);
        ItemStack gHose = unbreakable(Material.GOLD_LEGGINGS, 1);
        ItemStack gSch = unbreakable(Material.GOLD_BOOTS, 1);
        ItemStack gold2 = new ItemStack(Material.GOLD_INGOT, 2);
        ItemStack web = new ItemStack(Material.WEB, 1);
        ItemStack tnt = new ItemStack(Material.TNT, 1);
        ItemStack apple = new ItemStack(Material.APPLE, 2);
        ItemStack cake = new ItemStack(Material.CAKE, 1);
        ItemStack bow = unbreakable(Material.BOW, 1);
        ItemStack craftingTable = new ItemStack(Material.WORKBENCH, 1);
        ItemStack wSword = unbreakable(Material.WOOD_SWORD, 1);

        for (int f = 0; f < 8; f++) {
            if (steakLimit > 0) {
                items.add(steaks);
            }
            if (arrowLimit > 0) {
                items.add(arrows);
            }
            items.add(stick);
            items.add(flint);
            if (ghelmLimit > 0) {
                items.add(gHelm);
            }
            if (gchestLimit > 0) {
                items.add(gChest);
            }
            if (ghoseLimit > 0) {
                items.add(gHose);
            }
            if (gbootsLimit > 0) {
                items.add(gSch);
            }
            items.add(gold2);
            if (webLimit > 0) {
                items.add(web);
            }
            if (tntLimit > 0) {
                items.add(tnt);
            }
            items.add(apple);
            if (cakeLimit > 0) {
                items.add(cake);
            }
            if (wSwordLimit > 0) {
                items.add(wSword);
            }
        }

        for (int f = 0; f < 4; f++) {
            if (craftingLimit > 0) {
                items.add(craftingTable);
            }
            if (bowLimit > 0) {
                items.add(bow);
            }
        }

        items.add(enchBottle);

        return items;
    }

    private static List<ItemStack> getMediumItems() {
        List<ItemStack> items = new ArrayList<>();

        ItemStack iHelm = unbreakable(Material.IRON_HELMET, 1);
        ItemStack enchBottles = new ItemStack(Material.EXP_BOTTLE, 2);
        ItemStack webs = new ItemStack(Material.WEB, 2);
        ItemStack tnts = new ItemStack(Material.TNT, 2);
        ItemStack cHelm = unbreakable(Material.CHAINMAIL_HELMET, 1);
        ItemStack cChest = unbreakable(Material.CHAINMAIL_CHESTPLATE, 1);
        ItemStack cHose = unbreakable(Material.CHAINMAIL_LEGGINGS, 1);
        ItemStack cSch = unbreakable(Material.CHAINMAIL_BOOTS, 1);
        ItemStack arrows = new ItemStack(Material.ARROW, 2);
        ItemStack bow = unbreakable(Material.BOW, 1);
        ItemStack sSword = unbreakable(Material.STONE_SWORD, 1);
        ItemStack stick = new ItemStack(Material.STICK, 1);
        ItemStack flint = new ItemStack(Material.FLINT, 1);
        ItemStack iron = new ItemStack(Material.IRON_INGOT, 1);
        ItemStack craftingTable = new ItemStack(Material.WORKBENCH, 1);
        ItemStack cake = new ItemStack(Material.CAKE, 1);
        ItemStack apple = new ItemStack(Material.APPLE, 1);
        ItemStack gold2 = new ItemStack(Material.GOLD_INGOT, 2);
        ItemStack steaks = new ItemStack(Material.COOKED_BEEF, 2);

        for (int f = 0; f < 4; f++) {
            if (webLimit > 1) {
                items.add(webs);
            }
            if (ihelmLimit > 0) {
                items.add(iHelm);
            }
            if (tntLimit > 1) {
                items.add(tnts);
            }
            if (chelmLimit > 0) {
                items.add(cHelm);
            }
            if (cchestLimit > 0) {
                items.add(cChest);
            }
            if (choseLimit > 0) {
                items.add(cHose);
                items.add(cHose);
            }
            if (cbootsLimit > 0) {
                items.add(cSch);
            }
            if (arrowLimit > 0) {
                items.add(arrows);
            }
            if (sSwordLimit > 0) {
                items.add(sSword);
            }
            items.add(stick);
            items.add(flint);
            if (cakeLimit > 0) {
                items.add(cake);
            }
            items.add(apple);
            items.add(gold2);
            if (steakLimit > 0) {
                items.add(steaks);
            }
            items.add(apple);
        }

        for (int f = 0; f < 2; f++) {
            if (craftingLimit > 0) {
                items.add(craftingTable);
            }
        }

        items.add(enchBottles);
        if (bowLimit > 0) {
            items.add(bow);
        }
        items.add(iron);

        return items;
    }

    private static List<ItemStack> getHardItems() {
        List<ItemStack> items = new ArrayList<>();

        ItemStack iHelm = unbreakable(Material.IRON_HELMET, 1);
        ItemStack iChest = unbreakable(Material.IRON_CHESTPLATE, 1);
        ItemStack iHose = unbreakable(Material.IRON_LEGGINGS, 1);
        ItemStack iSch = unbreakable(Material.IRON_BOOTS, 1);
        ItemStack iron = new ItemStack(Material.IRON_INGOT, 1);
        ItemStack dia = new ItemStack(Material.DIAMOND, 1);
        ItemStack enchBottle = new ItemStack(Material.EXP_BOTTLE, 1);
        ItemStack ench = new ItemStack(Material.ENCHANTMENT_TABLE, 1);
        ItemStack craftingTable = new ItemStack(Material.WORKBENCH, 1);
        ItemStack bow = unbreakable(Material.BOW, 1);
        ItemStack arrows = new ItemStack(Material.ARROW, 2);
        ItemStack webs = new ItemStack(Material.WEB, 2);
        ItemStack tnt = new ItemStack(Material.TNT, 1);
        ItemStack steaks = new ItemStack(Material.COOKED_BEEF, 2);
        ItemStack sSword = unbreakable(Material.STONE_SWORD, 1);

        for (int f = 0; f < 32; f++) {
            if (ihelmLimit > 0) {
                items.add(iHelm);
            }
            if (ichestLimit > 0) {
                items.add(iChest);
            }
            if (ihoseLimit > 0) {
                items.add(iHose);
            }
            if (enchLimit > 0) {
                items.add(ench);
            }
            if (arrowLimit > 0) {
                items.add(arrows);
            }
            if (webLimit > 1) {
                items.add(webs);
            }
            if (tntLimit > 0) {
                items.add(tnt);
            }
            if (steakLimit > 0) {
                items.add(steaks);
            }
            if (sSwordLimit > 0) {
                items.add(sSword);
            }
        }

        for (int f = 0; f < 16; f++) {
            if (ibootsLimit > 0) {
                items.add(iSch);
            }
            if (craftingLimit > 0) {
                items.add(craftingTable);
            }
            items.add(enchBottle);
        }

        for (int f = 0; f < 8; f++) {
            if (bowLimit > 0) {
                items.add(bow);
            }
            items.add(iron);
        }

        items.add(dia);

        return items;
    }

    private static List<ItemStack> getUltraItems() {
        List<ItemStack> items = new ArrayList<>();

        ItemStack iron = new ItemStack(Material.IRON_INGOT, 1);
        ItemStack dia = new ItemStack(Material.DIAMOND, 1);
        ItemStack enchBottles = new ItemStack(Material.EXP_BOTTLE, 2);
        ItemStack ench = new ItemStack(Material.ENCHANTMENT_TABLE, 1);
        ItemStack iHelm = unbreakable(Material.IRON_HELMET, 1);
        ItemStack iChest = unbreakable(Material.IRON_CHESTPLATE, 1);
        ItemStack iHose = unbreakable(Material.IRON_LEGGINGS, 1);
        ItemStack iSch = unbreakable(Material.IRON_BOOTS, 1);
        ItemStack sSword = unbreakable(Material.STONE_SWORD, 1);
        ItemStack bow = unbreakable(Material.BOW, 1);
        ItemStack webs = new ItemStack(Material.WEB, 2);
        ItemStack tnts = new ItemStack(Material.TNT, 2);
        ItemStack healBottles = new Potion(PotionType.INSTANT_HEAL, 1, true).toItemStack(2);

        for (int f = 0; f < 16; f++) {
            items.add(enchBottles);
            items.add(iron);
            if (enchLimit > 0) {
                items.add(ench);
            }
            if (ihelmLimit > 0) {
                items.add(iHelm);
            }
            if (ichestLimit > 0) {
                items.add(iChest);
            }
            if (ihoseLimit > 0) {
                items.add(iHose);
            }
            if (ibootsLimit > 0) {
                items.add(iSch);
            }
            if (sSwordLimit > 0) {
                items.add(sSword);
            }
            if (webLimit > 1) {
                items.add(webs);
            }
            if (tntLimit > 1) {
                items.add(tnts);
            }
            items.add(healBottles);
            items.add(healBottles);
        }

        for (int f = 0; f < 4; f++) {
            if (bowLimit > 0) {
                items.add(bow);
            }
        }

        items.add(dia);

        return items;
    }

    private static Inventory getEasyInv(int modul) {
        Inventory inv = Bukkit.createInventory(null, 27, "Modul " + modul);
        List<ItemStack> items = getEasyItems();
        Collections.shuffle(items);
        Collections.shuffle(slots);
        for (int i = 0; i < getRdmNumberBetween(4, 5); i++) {
            inv.setItem(slots.get(i), items.get(i));
            Material itemType = items.get(i).getType();
            switch (itemType) {
                case WOOD_SWORD:
                    wSwordLimit--;
                    break;
                case STONE_SWORD:
                    sSwordLimit--;
                    break;
                case BOW:
                    bowLimit--;
                    break;
                case TNT:
                    tntLimit--;
                    if (items.get(i).getAmount() == 2) tntLimit--;
                    break;
                case WEB:
                    webLimit--;
                    if (items.get(i).getAmount() == 2) webLimit--;
                    break;
                case ARROW:
                    arrowLimit--;
                    arrowLimit--;
                    break;
                case CAKE:
                    cakeLimit--;
                    break;
                case COOKED_BEEF:
                    steakLimit--;
                    steakLimit--;
                    break;
                case ENCHANTMENT_TABLE:
                    enchLimit--;
                    break;
                case WORKBENCH:
                    craftingLimit--;
                    break;
                case GOLD_HELMET:
                    ghelmLimit--;
                    break;
                case GOLD_CHESTPLATE:
                    gchestLimit--;
                    break;
                case GOLD_LEGGINGS:
                    ghoseLimit--;
                    break;
                case GOLD_BOOTS:
                    gbootsLimit--;
                    break;
                case CHAINMAIL_HELMET:
                    chelmLimit--;
                    break;
                case CHAINMAIL_CHESTPLATE:
                    cchestLimit--;
                    break;
                case CHAINMAIL_LEGGINGS:
                    choseLimit--;
                    break;
                case CHAINMAIL_BOOTS:
                    cbootsLimit--;
                    break;
                case IRON_HELMET:
                    ihelmLimit--;
                    break;
                case IRON_CHESTPLATE:
                    ichestLimit--;
                    break;
                case IRON_LEGGINGS:
                    ihoseLimit--;
                    break;
                case IRON_BOOTS:
                    ibootsLimit--;
                    break;
            }
            items.removeIf(itemStack -> itemStack.getType() == itemType);
        }
        return inv;
    }

    private static Inventory getMediumInv(int modul) {
        Inventory inv = Bukkit.createInventory(null, 27, "Modul " + modul);
        List<ItemStack> items = getMediumItems();
        Collections.shuffle(items);
        Collections.shuffle(slots);
        for (int i = 0; i < getRdmNumberBetween(3, 4); i++) {
            inv.setItem(slots.get(i), items.get(i));
            Material itemType = items.get(i).getType();
            switch (itemType) {
                case WOOD_SWORD:
                    wSwordLimit--;
                    break;
                case STONE_SWORD:
                    sSwordLimit--;
                    break;
                case BOW:
                    bowLimit--;
                    break;
                case TNT:
                    tntLimit--;
                    if (items.get(i).getAmount() == 2) tntLimit--;
                    break;
                case WEB:
                    webLimit--;
                    if (items.get(i).getAmount() == 2) webLimit--;
                    break;
                case ARROW:
                    arrowLimit--;
                    arrowLimit--;
                    break;
                case CAKE:
                    cakeLimit--;
                    break;
                case COOKED_BEEF:
                    steakLimit--;
                    steakLimit--;
                    break;
                case ENCHANTMENT_TABLE:
                    enchLimit--;
                    break;
                case WORKBENCH:
                    craftingLimit--;
                    break;
                case GOLD_HELMET:
                    ghelmLimit--;
                    break;
                case GOLD_CHESTPLATE:
                    gchestLimit--;
                    break;
                case GOLD_LEGGINGS:
                    ghoseLimit--;
                    break;
                case GOLD_BOOTS:
                    gbootsLimit--;
                    break;
                case CHAINMAIL_HELMET:
                    chelmLimit--;
                    break;
                case CHAINMAIL_CHESTPLATE:
                    cchestLimit--;
                    break;
                case CHAINMAIL_LEGGINGS:
                    choseLimit--;
                    break;
                case CHAINMAIL_BOOTS:
                    cbootsLimit--;
                    break;
                case IRON_HELMET:
                    ihelmLimit--;
                    break;
                case IRON_CHESTPLATE:
                    ichestLimit--;
                    break;
                case IRON_LEGGINGS:
                    ihoseLimit--;
                    break;
                case IRON_BOOTS:
                    ibootsLimit--;
                    break;
            }
            items.removeIf(itemStack -> itemStack.getType() == itemType);
        }
        return inv;
    }

    private static Inventory getHardInv(int modul) {
        Inventory inv = Bukkit.createInventory(null, 27, "Modul " + modul);
        List<ItemStack> items = getHardItems();
        Collections.shuffle(items);
        Collections.shuffle(slots);
        for (int i = 0; i < getRdmNumberBetween(3, 5); i++) {
            inv.setItem(slots.get(i), items.get(i));
            Material itemType = items.get(i).getType();
            switch (itemType) {
                case WOOD_SWORD:
                    wSwordLimit--;
                    break;
                case STONE_SWORD:
                    sSwordLimit--;
                    break;
                case BOW:
                    bowLimit--;
                    break;
                case TNT:
                    tntLimit--;
                    if (items.get(i).getAmount() == 2) tntLimit--;
                    break;
                case WEB:
                    webLimit--;
                    if (items.get(i).getAmount() == 2) webLimit--;
                    break;
                case ARROW:
                    arrowLimit--;
                    arrowLimit--;
                    break;
                case CAKE:
                    cakeLimit--;
                    break;
                case COOKED_BEEF:
                    steakLimit--;
                    steakLimit--;
                    break;
                case ENCHANTMENT_TABLE:
                    enchLimit--;
                    break;
                case WORKBENCH:
                    craftingLimit--;
                    break;
                case GOLD_HELMET:
                    ghelmLimit--;
                    break;
                case GOLD_CHESTPLATE:
                    gchestLimit--;
                    break;
                case GOLD_LEGGINGS:
                    ghoseLimit--;
                    break;
                case GOLD_BOOTS:
                    gbootsLimit--;
                    break;
                case CHAINMAIL_HELMET:
                    chelmLimit--;
                    break;
                case CHAINMAIL_CHESTPLATE:
                    cchestLimit--;
                    break;
                case CHAINMAIL_LEGGINGS:
                    choseLimit--;
                    break;
                case CHAINMAIL_BOOTS:
                    cbootsLimit--;
                    break;
                case IRON_HELMET:
                    ihelmLimit--;
                    break;
                case IRON_CHESTPLATE:
                    ichestLimit--;
                    break;
                case IRON_LEGGINGS:
                    ihoseLimit--;
                    break;
                case IRON_BOOTS:
                    ibootsLimit--;
                    break;
            }
            items.removeIf(itemStack -> itemStack.getType() == itemType);
        }
        return inv;
    }

    private static Inventory getUltraInv(int modul) {
        Inventory inv = Bukkit.createInventory(null, 27, "Modul " + modul);
        List<ItemStack> items = getUltraItems();
        Collections.shuffle(items);
        Collections.shuffle(slots);
        for (int i = 0; i < getRdmNumberBetween(2, 4); i++) {
            inv.setItem(slots.get(i), items.get(i));
            Material itemType = items.get(i).getType();
            switch (itemType) {
                case WOOD_SWORD:
                    wSwordLimit--;
                    break;
                case STONE_SWORD:
                    sSwordLimit--;
                    break;
                case BOW:
                    bowLimit--;
                    break;
                case TNT:
                    tntLimit--;
                    if (items.get(i).getAmount() == 2) tntLimit--;
                    break;
                case WEB:
                    webLimit--;
                    if (items.get(i).getAmount() == 2) webLimit--;
                    break;
                case ARROW:
                    arrowLimit--;
                    arrowLimit--;
                    break;
                case CAKE:
                    cakeLimit--;
                    break;
                case COOKED_BEEF:
                    steakLimit--;
                    steakLimit--;
                    break;
                case ENCHANTMENT_TABLE:
                    enchLimit--;
                    break;
                case WORKBENCH:
                    craftingLimit--;
                    break;
                case GOLD_HELMET:
                    ghelmLimit--;
                    break;
                case GOLD_CHESTPLATE:
                    gchestLimit--;
                    break;
                case GOLD_LEGGINGS:
                    ghoseLimit--;
                    break;
                case GOLD_BOOTS:
                    gbootsLimit--;
                    break;
                case CHAINMAIL_HELMET:
                    chelmLimit--;
                    break;
                case CHAINMAIL_CHESTPLATE:
                    cchestLimit--;
                    break;
                case CHAINMAIL_LEGGINGS:
                    choseLimit--;
                    break;
                case CHAINMAIL_BOOTS:
                    cbootsLimit--;
                    break;
                case IRON_HELMET:
                    ihelmLimit--;
                    break;
                case IRON_CHESTPLATE:
                    ichestLimit--;
                    break;
                case IRON_LEGGINGS:
                    ihoseLimit--;
                    break;
                case IRON_BOOTS:
                    ibootsLimit--;
                    break;
            }
            items.removeIf(itemStack -> itemStack.getType() == itemType);
        }
        return inv;
    }

    private static int getRdmNumberBetween(int min, int max) {
        return new Random().nextInt((max - min) + 1) + min;
    }

    private static ItemStack unbreakable(Material material, int amount) {
        ItemStack item = new ItemStack(material, amount);
        ItemMeta itemMeta = item.getItemMeta();
        itemMeta.spigot().setUnbreakable(true);
        item.setItemMeta(itemMeta);
        return item;
    }
}

