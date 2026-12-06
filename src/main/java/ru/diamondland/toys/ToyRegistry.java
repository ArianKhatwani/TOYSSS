package ru.diamondland.toys;

import org.bukkit.Material;
import java.util.*;

public final class ToyRegistry {
    private final Map<String, ToyDefinition> toys = new LinkedHashMap<>();
    public ToyRegistry() {
        add("bear","Плюшевый мишка",ToyDefinition.Rarity.COMMON,"Мягкий мишка в шапке Санты.");
        add("penguin","Снежный пингвин",ToyDefinition.Rarity.UNCOMMON,"Пингвин в тёплом шарфе.");
        add("cat","Новогодний котик",ToyDefinition.Rarity.RARE,"Праздничный котик с колокольчиком.");
        add("polar_bear","Белый медвежонок",ToyDefinition.Rarity.UNCOMMON,"Маленький полярный медвежонок.");
        add("reindeer","Олень с красным носом",ToyDefinition.Rarity.EPIC,"Помощник новогодних саней.");
        add("snowman","Снеговик",ToyDefinition.Rarity.COMMON,"Снеговик с морковным носом.");
        add("santa","Санта-Клаус",ToyDefinition.Rarity.EPIC,"Миниатюрный зимний волшебник.");
        add("gingerbread","Пряничный человечек",ToyDefinition.Rarity.RARE,"Сладкий пряничный человечек.");
        add("elf","Эльф-помощник",ToyDefinition.Rarity.RARE,"Хранитель праздничных подарков.");
        add("ice_dragon","Ледяной дракон",ToyDefinition.Rarity.LEGENDARY,"Редкий дракон северного сияния.");
        add("gift","Подарочная коробка",ToyDefinition.Rarity.COMMON,"Коробка с золотым бантом.");
        add("tree","Мини-ёлка",ToyDefinition.Rarity.UNCOMMON,"Украшенная праздничная ёлочка.");
        add("snow_globe","Снежный шар",ToyDefinition.Rarity.LEGENDARY,"Снежный шар с зимней деревней.");
        add("lantern","Волшебный фонарь",ToyDefinition.Rarity.EPIC,"Фонарь с тёплым магическим светом.");
        add("music_box","Музыкальная шкатулка",ToyDefinition.Rarity.LEGENDARY,"Шкатулка с праздничной звездой.");
    }
    private void add(String id,String name,ToyDefinition.Rarity rarity,String desc) {
        toys.put(id,new ToyDefinition(id,name,rarity,desc,1001+toys.size(),Material.PAPER));
    }
    public ToyDefinition get(String id) { return toys.get(id.toLowerCase(Locale.ROOT)); }
    public Collection<ToyDefinition> all() { return Collections.unmodifiableCollection(toys.values()); }
}
