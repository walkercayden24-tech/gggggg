package eu.codexe.trimssmp;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

public final class ArmorManager {
    private final TrimsSMP plugin;

    public ArmorManager(TrimsSMP plugin) { this.plugin = plugin; }

    public record Tier(int kills, String material, int protection, int unbreaking) {}

    public Tier tierFor(int kills) {
        Tier best = null;
        for (Tier t : plugin.tiers()) {
            if (kills >= t.kills()) best = t;
        }
        return best != null ? best : plugin.tiers().get(0);
    }

    /** Applies the player's progression armor and their actual Minecraft armor trim. */
    public void apply(Player p, int kills) {
        PlayerData playerData = plugin.data().get(p.getUniqueId());
        TrimType trimType = playerData == null ? TrimType.SENTRY : playerData.trim();
        Tier tier = tierFor(kills);
        EntityEquipment eq = p.getEquipment();
        if (eq == null) return;

        Material[] mats = armorMaterials(tier.material());
        ItemStack[] pieces = {
                eq.getHelmet(), eq.getChestplate(), eq.getLeggings(), eq.getBoots()
        };

        ArmorTrim visualTrim = new ArmorTrim(trimMaterial(trimType), trimPattern(trimType));

        for (int i = 0; i < pieces.length; i++) {
            ItemStack old = pieces[i];
            ItemStack upgraded;

            // Recreate missing pieces so the full set is restored on join/respawn.
            if (old == null || old.getType().isAir()) {
                upgraded = new ItemStack(mats[i]);
            } else {
                upgraded = old.clone();
                if (!upgraded.getType().name().startsWith(tier.material())) {
                    upgraded.setType(mats[i]);
                }
            }

            upgraded.removeEnchantment(Enchantment.PROTECTION);
            upgraded.removeEnchantment(Enchantment.UNBREAKING);
            if (tier.protection() > 0) upgraded.addUnsafeEnchantment(Enchantment.PROTECTION, tier.protection());
            if (tier.unbreaking() > 0) upgraded.addUnsafeEnchantment(Enchantment.UNBREAKING, tier.unbreaking());

            if (upgraded.getItemMeta() instanceof ArmorMeta meta) {
                meta.setTrim(visualTrim);
                upgraded.setItemMeta(meta);
            }
            pieces[i] = upgraded;
        }

        eq.setHelmet(pieces[0]);
        eq.setChestplate(pieces[1]);
        eq.setLeggings(pieces[2]);
        eq.setBoots(pieces[3]);
    }

    private TrimPattern trimPattern(TrimType trim) {
        return switch (trim) {
            case SENTRY -> TrimPattern.SENTRY;
            case DUNE -> TrimPattern.DUNE;
            case COAST -> TrimPattern.COAST;
            case WILD -> TrimPattern.WILD;
            case WARD -> TrimPattern.WARD;
            case EYE -> TrimPattern.EYE;
            case VEX -> TrimPattern.VEX;
            case TIDE -> TrimPattern.TIDE;
            case SNOUT -> TrimPattern.SNOUT;
            case RIB -> TrimPattern.RIB;
            case SPIRE -> TrimPattern.SPIRE;
            case WAYFINDER -> TrimPattern.WAYFINDER;
            case SHAPER -> TrimPattern.SHAPER;
            case SILENCE -> TrimPattern.SILENCE;
            case RAISER -> TrimPattern.RAISER;
            case HOST -> TrimPattern.HOST;
            case FLOW -> TrimPattern.FLOW;
            case BOLT -> TrimPattern.BOLT;
        };
    }

    // Rarity controls the trim's color, so the visual trim reflects the assigned rarity.
    private TrimMaterial trimMaterial(TrimType trim) {
        return switch (plugin.trimRarity(trim)) {
            case COMMON -> TrimMaterial.IRON;
            case UNCOMMON -> TrimMaterial.GOLD;
            case RARE -> TrimMaterial.DIAMOND;
            case LEGENDARY -> TrimMaterial.NETHERITE;
        };
    }

    private Material[] armorMaterials(String tier) {
        return switch (tier) {
            case "IRON" -> new Material[]{Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS};
            case "DIAMOND" -> new Material[]{Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE, Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS};
            case "NETHERITE" -> new Material[]{Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS};
            default -> new Material[]{Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS};
        };
    }

    /** Gives the starting leather set to a new player. */
    public void giveStarterSet(Player p) {
        EntityEquipment eq = p.getEquipment();
        if (eq == null) return;
        eq.setHelmet(new ItemStack(Material.LEATHER_HELMET));
        eq.setChestplate(new ItemStack(Material.LEATHER_CHESTPLATE));
        eq.setLeggings(new ItemStack(Material.LEATHER_LEGGINGS));
        eq.setBoots(new ItemStack(Material.LEATHER_BOOTS));
    }
}
