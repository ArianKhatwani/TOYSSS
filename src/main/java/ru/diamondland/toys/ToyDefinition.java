package ru.diamondland.toys;

import org.bukkit.ChatColor;
import org.bukkit.Material;

public record ToyDefinition(String id, String name, Rarity rarity, String description, int modelData, Material baseMaterial) {
    public enum Rarity {
        COMMON("Обычная", ChatColor.WHITE), UNCOMMON("Необычная", ChatColor.GREEN),
        RARE("Редкая", ChatColor.AQUA), EPIC("Эпическая", ChatColor.LIGHT_PURPLE),
        LEGENDARY("Легендарная", ChatColor.GOLD);
        private final String display; private final ChatColor color;
        Rarity(String display, ChatColor color) { this.display = display; this.color = color; }
        public String display() { return display; }
        public ChatColor color() { return color; }
    }
}
