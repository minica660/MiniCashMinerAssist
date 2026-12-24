package MiniCash;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.util.UUID;

public class AssistGUIHolder implements InventoryHolder {

    private final UUID targetUUID;

    public AssistGUIHolder(UUID targetUUID) {

        this.targetUUID = targetUUID;
    }


    @Override
    public Inventory getInventory() {
        return null;
    }

    public UUID getTargetUUID(){
        return targetUUID;
    }



}
