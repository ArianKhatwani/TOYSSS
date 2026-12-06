package ru.diamondland.toys;

import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.*;
import java.util.*;

public final class ToyCommand implements CommandExecutor, TabCompleter {
    private final DiamondToysPlugin plugin;
    public ToyCommand(DiamondToysPlugin plugin){this.plugin=plugin;}
    private boolean admin(CommandSender s){if(s.hasPermission("diamondtoys.admin"))return true;s.sendMessage(plugin.msg("no-permission"));return false;}
    @Override public boolean onCommand(CommandSender s,Command c,String label,String[] a){
        if(a.length==0){if(s instanceof Player p)plugin.getMenu().open(p);else s.sendMessage("/toys list");return true;}
        switch(a[0].toLowerCase(Locale.ROOT)){
            case "list"->{s.sendMessage(ChatColor.GOLD+"Игрушки DiamondToys:");for(ToyDefinition t:plugin.getRegistry().all())s.sendMessage(t.rarity().color()+t.id()+ChatColor.GRAY+" — "+t.name());}
            case "give"->{
                if(!admin(s))return true;if(a.length<3){s.sendMessage("/toys give <игрок> <игрушка> [количество]");return true;}
                Player target=Bukkit.getPlayerExact(a[1]);ToyDefinition toy=plugin.getRegistry().get(a[2]);
                if(target==null||toy==null){s.sendMessage(plugin.msg("invalid-toy"));return true;}
                int amount=1;try{if(a.length>3)amount=Math.max(1,Math.min(64,Integer.parseInt(a[3])));}catch(NumberFormatException ex){s.sendMessage("Количество должно быть числом.");return true;}
                Map<Integer,ItemStack> overflow=target.getInventory().addItem(plugin.getItemFactory().create(toy,amount));
                overflow.values().forEach(it->target.getWorld().dropItemNaturally(target.getLocation(),it));
                s.sendMessage(ChatColor.GREEN+"Выдано: "+toy.name()+" игроку "+target.getName());
                plugin.getLogger().info(s.getName()+" выдал "+amount+"x "+toy.id()+" игроку "+target.getName());
            }
            case "reload"->{if(!admin(s))return true;plugin.reloadConfig();s.sendMessage(ChatColor.GREEN+"Конфигурация перезагружена.");}
            case "editor"->{if(!admin(s))return true;if(s instanceof Player p)plugin.getMenu().open(p);}
            case "remove"->{
                if(!admin(s)||!(s instanceof Player p))return true;
                Entity e=p.getTargetEntity((int)Math.ceil(plugin.getConfig().getDouble("settings.interaction-distance",5)));
                UUID id=e==null?null:plugin.getPlacement().idFrom(e);
                if(id==null){p.sendMessage(ChatColor.RED+"Посмотрите на игрушку.");return true;}
                plugin.getPlacement().remove(id);p.sendMessage(ChatColor.GREEN+"Игрушка удалена.");
            }
            case "inspect"->{
                if(!(s instanceof Player p))return true;Entity e=p.getTargetEntity(6);UUID id=e==null?null:plugin.getPlacement().idFrom(e);
                ToyStorage.PlacedToy t=id==null?null:plugin.getStorage().get(id);
                if(t==null)p.sendMessage(ChatColor.RED+"Игрушка не найдена.");
                else p.sendMessage(ChatColor.GOLD+"Тип: "+t.toyId()+" | Владелец: "+Bukkit.getOfflinePlayer(t.owner()).getName()+" | ID: "+id);
            }
            case "rotate"->{
                if(!(s instanceof Player p))return true;float degrees=15;
                try{if(a.length>1)degrees=Float.parseFloat(a[1]);}catch(NumberFormatException ex){p.sendMessage("Укажите угол числом.");return true;}
                Entity e=p.getTargetEntity(6);UUID id=e==null?null:plugin.getPlacement().idFrom(e);
                ToyStorage.PlacedToy t=id==null?null:plugin.getStorage().get(id);
                if(t==null){p.sendMessage(ChatColor.RED+"Посмотрите на игрушку.");return true;}
                if(!p.hasPermission("diamondtoys.admin")&&!t.owner().equals(p.getUniqueId())){p.sendMessage(plugin.msg("not-owner"));return true;}
                plugin.getPlacement().rotate(id,degrees);p.sendMessage(ChatColor.GREEN+"Поворот: "+degrees+"°");
            }
            case "rename"->{
                if(!(s instanceof Player p)||p.getInventory().getItemInMainHand().getType()==Material.AIR)return true;
                if(!plugin.getItemFactory().isToy(p.getInventory().getItemInMainHand())){p.sendMessage("Возьмите игрушку в руку.");return true;}
                if(a.length<2){p.sendMessage("/toys rename <название>");return true;}
                ItemStack item=p.getInventory().getItemInMainHand();var meta=item.getItemMeta();
                meta.setDisplayName(ChatColor.translateAlternateColorCodes('&',String.join(" ",Arrays.copyOfRange(a,1,a.length))));
                item.setItemMeta(meta);p.sendMessage(ChatColor.GREEN+"Название изменено.");
            }
            default->s.sendMessage("/toys [list|give|reload|remove|editor|inspect|rotate|rename]");
        }
        return true;
    }
    @Override public List<String> onTabComplete(CommandSender s,Command c,String a,String[] args){
        if(args.length==1)return Arrays.asList("list","give","reload","remove","editor","inspect","rotate","rename");
        if(args.length==3&&args[0].equalsIgnoreCase("give"))return plugin.getRegistry().all().stream().map(ToyDefinition::id).toList();
        if(args.length==2&&args[0].equalsIgnoreCase("give"))return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
        return List.of();
    }
}
