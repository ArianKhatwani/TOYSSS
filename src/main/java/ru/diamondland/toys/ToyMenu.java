package ru.diamondland.toys;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.*;

public final class ToyMenu implements Listener {
    private final DiamondToysPlugin plugin;
    private final String title=ChatColor.DARK_GREEN+"❄ "+ChatColor.RED+"DiamondToys "+ChatColor.GOLD+"✦";
    public ToyMenu(DiamondToysPlugin plugin){this.plugin=plugin;}
    public void open(Player p){
        Inventory inv=Bukkit.createInventory(null,54,title);
        int slot=10;
        for(ToyDefinition t:plugin.getRegistry().all()){
            inv.setItem(slot,plugin.getItemFactory().create(t,1));
            slot++; if(slot%9==8)slot+=2;
        }
        ItemStack info=new ItemStack(Material.NETHER_STAR); ItemMeta m=info.getItemMeta();
        m.setDisplayName(ChatColor.GOLD+"Коллекция DiamondToys");
        m.setLore(List.of(ChatColor.GRAY+"Выберите игрушку, чтобы изучить её.","",ChatColor.GREEN+"/toys list",ChatColor.YELLOW+"Администраторам: /toys editor"));
        info.setItemMeta(m); inv.setItem(49,info);
        p.openInventory(inv);
    }
    @EventHandler public void click(InventoryClickEvent e){
        if(e.getView().getTitle().equals(title)){e.setCancelled(true);}
    }
}
