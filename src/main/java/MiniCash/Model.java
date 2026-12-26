package MiniCash;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

public class Model {

    private MiniCashShigenAssist plugin;

    private boolean serverNightVision = true;
    private boolean serverDurability = true;
    private boolean serverElytra = true;

    private final Map<UUID, Integer> elytra = new HashMap<>();

    private final Set<UUID> checkNightVision = new HashSet<>();
    private final Set<UUID> checkDurability = new HashSet<>();

    public Model(MiniCashShigenAssist plugin) {
        this.plugin = plugin;
    }


    public void loadServerSettings() {

        FileConfiguration config = plugin.getConfig();
        this.serverNightVision = config.getBoolean("night_vision", true);
        this.serverDurability = config.getBoolean("Durability_value", true);
        this.serverElytra = config.getBoolean("elytra", true);

        if (!this.serverNightVision) {
            for (UUID uuid : checkNightVision) {
                Player player = Bukkit.getPlayer(uuid);
                if (player != null && player.isOnline()) {
                    player.removePotionEffect(PotionEffectType.NIGHT_VISION);
                }
            }
        }
    }

    public boolean isServerNightVision() {
        return serverNightVision;
    }

    public boolean isServerDurability() {
        return serverDurability;
    }

    public boolean isServerElytra() {
        return serverElytra;
    }


    public Map<UUID,Integer> getElytra() {
        return elytra;
    }
    public void setElytra(UUID id, Integer amount) {

        elytra.put(id,amount);

    }

    public void removeElytra(UUID uuid) {
        elytra.remove(uuid);
    }


    public Set<UUID> getCheckNightVision() {
        return checkNightVision;
    }

    public void setCheckNightVision(UUID id) {
        checkNightVision.add(id);
    }

    public void removeCheckNightVision(UUID id) {
        checkNightVision.remove(id);
    }

    public Set<UUID> getCheckDurability() {
        return checkDurability;
    }

    public void setCheckDurability(UUID id) {
        checkDurability.add(id);
    }

    public void removeCheckDurability(UUID id) {
        checkDurability.remove(id);
    }


    public void nightVision() {

        Bukkit.getScheduler().runTaskTimer(plugin, () -> {

            if (!serverNightVision) {
                return;
            }

            getCheckNightVision().forEach((uuid)->{

                Player player = Bukkit.getPlayer(uuid);

                if(player != null && player.isOnline()) {

                    if (Listener.isDisableWorld(player.getWorld().getName())){
                        return;
                    }

                    if (!player.hasPermission("mshigenassist.assist.night")){
                        return;
                    }

                    player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 1000, 1, false, false));

                }
            });

            }, 0L, 600L);

    }


}
