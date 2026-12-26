package MiniCash;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class Listener implements org.bukkit.event.Listener {

    private final MiniCashShigenAssist plugin;
    private final Model model;

    private final Map<UUID,FileConfiguration> playersConfigs = new HashMap<>();

    // 無効化するワールド名一覧
    private static final Set<String> disableWorlds = new HashSet<>();

    public Listener(MiniCashShigenAssist plugin, Model model) {
        this.plugin = plugin;
        this.model = model;
    }

    private File folder;

    public void loadConfigs(){

        folder = new File(plugin.getDataFolder(), "players");
        if (!folder.exists()){
            folder.mkdirs();
        }

        disableWorlds.clear();
        disableWorlds.addAll(plugin.getConfig().getStringList("disable-world"));

        model.loadServerSettings();

    }

    public void addPlayerConfig(UUID uuid,FileConfiguration playerConfig){

        if (playersConfigs.containsKey(uuid)){
            return;
        }

        playersConfigs.put(uuid,playerConfig);

    }

    public static boolean isDisableWorld(String worldName){
        return disableWorlds.contains(worldName);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event){

        Player player  = event.getPlayer();


        File playerFile = new File(plugin.getDataFolder(), "players/" + player.getUniqueId() + ".yml");

        if (!playerFile.getParentFile().exists()) {
            playerFile.getParentFile().mkdirs();
        }

        if (!playerFile.exists()){
            try {
                playerFile.createNewFile();

                FileConfiguration playerConfig = YamlConfiguration.loadConfiguration(playerFile);

                playerConfig.set("name",  player.getName());
                playerConfig.set("uuid",  player.getUniqueId().toString());
                playerConfig.set("night_vision",false);
                playerConfig.set("Durability_value",false);
                playerConfig.set("elytra",false);
                playerConfig.save(playerFile);

                addPlayerConfig(player.getUniqueId() ,playerConfig);


                plugin.getLogger().info(player.getName() + " のデータファイルを作成しました！");

            } catch (IOException e) {

                player.sendMessage(e.getMessage());

                plugin.getLogger().severe(e.getMessage());

            }

        }else {

            player.sendMessage(MiniCashShigenAssist.getMessage(
                    Component.text(" /minerassistで補助機能のON,OFFを切り替えられます")
            ));

            FileConfiguration playerConfig = YamlConfiguration.loadConfiguration(playerFile);


            addPlayerConfig(player.getUniqueId() ,playerConfig);


            if(playerConfig.getBoolean("night_vision")){
                model.setCheckNightVision(player.getUniqueId());
            }

            if (playerConfig.getBoolean("Durability_value")) {
                model.setCheckDurability(player.getUniqueId());
            }


        }


    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event){

        UUID uuid = event.getPlayer().getUniqueId();

        if (model.getCheckNightVision().contains(uuid)){
            model.removeCheckNightVision(uuid);
        }

        if (model.getCheckDurability().contains(uuid)){
            model.removeCheckDurability(uuid);
        }

        if (model.getElytra().containsKey(uuid)){
            model.removeElytra(uuid);
        }

        playersConfigs.remove(uuid);

    }


    @EventHandler
    public void inventoryClick(InventoryClickEvent event){

        if (event.getCurrentItem() == null){
            return;
        }

        Player player = (Player) event.getWhoClicked();

        if ((event.getInventory().getHolder() instanceof AssistGUIHolder assistGUIHolder)) {

            event.setCancelled(true);

            UUID targetUUID = assistGUIHolder.getTargetUUID();
            int slot = event.getSlot();

            String configKey;
            String featureName;
            if (slot == 1) {
                configKey = "night_vision";
                featureName = "暗視";
            } else if (slot == 3) {
                configKey = "Durability_value";
                featureName = "耐久値警告";
            } else if (slot == 5) {
                configKey = "elytra";
                featureName = "エリトラ補助";
            } else {
                return;
            }


            Material clickedType = event.getCurrentItem().getType();

            if (!plugin.getConfig().getBoolean(configKey) || clickedType == Material.IRON_BARS) {

                net.kyori.adventure.sound.Sound sound = net.kyori.adventure.sound.Sound.sound(Key.key("entity.villager.no"), net.kyori.adventure.sound.Sound.Source.MASTER, 1F,1F);

                player.playSound(sound);

                return;
            }

            if (clickedType != Material.EMERALD_BLOCK && clickedType != Material.REDSTONE_BLOCK){
                return;
            }

            boolean nextState = (clickedType == Material.REDSTONE_BLOCK);

            File playerFile = new File(plugin.getDataFolder(), "players/" + targetUUID + ".yml");
            FileConfiguration playerConfig = playersConfigs.get(targetUUID);
            if (playerConfig == null) {
                if (!playerFile.exists()) return;
                playerConfig = YamlConfiguration.loadConfiguration(playerFile);
            }

            playerConfig.set(configKey, nextState);

            try {

                playerConfig.save(playerFile);

            } catch (IOException e) {

                player.sendMessage(MiniCashShigenAssist.getMessage(
                        Component.text(e.getMessage(), NamedTextColor.RED))
                );

                plugin.getLogger().severe(e.getMessage());

                return;
            }

            // 対象プレイヤーがオンラインの場合はメモリの方も更新
            if (playersConfigs.containsKey(targetUUID)) {

                if (slot == 1) {

                    if (nextState) {
                        model.setCheckNightVision(targetUUID);
                    }else {
                        model.removeCheckNightVision(targetUUID);
                    }

                } else if (slot == 3) {
                    if (nextState){
                        model.setCheckDurability(targetUUID);
                    }else{
                        model.removeCheckDurability(targetUUID);
                    }

                }

            }

            event.getInventory().setItem(slot, createToggleItem(featureName,true, nextState));

            String stateText = nextState ? "ON状態" : "OFF状態";
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
            player.sendMessage(MiniCashShigenAssist.getMessage(
                    Component.text(" " + featureName + stateText + "に変更しました", NamedTextColor.GOLD)
            ));



        }


    }

    @EventHandler
    public void playerSneak(PlayerToggleSneakEvent event) {

        Player player = event.getPlayer();


        ItemStack chestplate = player.getInventory().getChestplate();
        if (chestplate == null || chestplate.getType() != Material.ELYTRA) {
            return;
        }


        FileConfiguration playerConfig = playersConfigs.get(player.getUniqueId());

        if (playerConfig == null){
            return;
        }

        if (!model.isServerElytra()){
            return;
        }

        if (isDisableWorld(player.getWorld().getName())){
            return;
        }

        if (player.getGameMode() == GameMode.SPECTATOR){
            return;
        }

        if (!player.hasPermission("mshigenassist.assist.elytra")){
            return;
        }

        if(playerConfig.getBoolean("elytra")){

            if (player.hasMetadata("minicash_shigen_assist_cooldownd")){
                Component message = Component.text("クールダウン中です").color(NamedTextColor.RED);
                player.sendActionBar(message);
                return;
            }

            int time = 3;

            model.setElytra(player.getUniqueId(),time);



            new BukkitRunnable() {
            Component message = Component.text("???").color(NamedTextColor.GREEN);
            int charget = time;

                @Override
                public void run() {

                    if (!player.isSneaking()) {

                        model.removeElytra(player.getUniqueId());
//                        plugin.getLogger().info(player.getName() + "のremoveElytraメソッドを呼び出しました");

                        message = Component.text("チャージを中断しました").color(NamedTextColor.RED);


                        player.sendActionBar(message);

                        player.setMetadata("minicash_shigen_assist_cooldownd",new FixedMetadataValue(plugin, true));

                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            player.removeMetadata("minicash_shigen_assist_cooldownd",plugin);
                        },10);

                        this.cancel();
                        return;
                    }

                    if(charget > 0){

                        message = Component.text("チャージ完了まで").color(NamedTextColor.GREEN).append(Component.text(charget+ "...").color(NamedTextColor.YELLOW));

                        player.sendActionBar(message);

                    }else if(charget == 0){

                        cancel();

                        message = Component.text("ブースト！").color(NamedTextColor.BLUE);

                        player.sendActionBar(message);
                        player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1, 1);
                        model.removeElytra(player.getUniqueId());
//                        plugin.getLogger().info(player.getName() + "のブーストが完了したため、removeElytraメソッドを呼び出しました");


                        player.setMetadata("minicash_shigen_assist_cooldownd",new FixedMetadataValue(plugin, true));

                        if (isPlayerRealOnGround(player)){

                            Vector vector = new Vector(0,2.1,0);

                            player.setVelocity(vector);

                        }else {
                            Vector vector = player.getLocation().getDirection().multiply(1.7);

                            player.setVelocity(vector);
                        }


                        Bukkit.getScheduler().runTaskLater(plugin, () -> {

                            player.removeMetadata("minicash_shigen_assist_cooldownd",plugin);
                            message = Component.text("クールダウン終了").color(NamedTextColor.DARK_AQUA);
                            player.sendActionBar(message);

                        },80);

                        return;

                    }

                    charget--;

                }
            }.runTaskTimer(plugin, 0, 20);


        }



    }


    @EventHandler
    public void PlayerItemDamage(PlayerItemDamageEvent event) {

        Player player = event.getPlayer();

        if (!model.isServerDurability()){
            return;
        }

        if (isDisableWorld(player.getWorld().getName())){
            return;
        }

        if (!model.getCheckDurability().contains(player.getUniqueId())) {
            return;
        }

        if (!player.hasPermission("mshigenassist.assist.durability")){
            return;
        }

        if (event.getItem().getItemMeta() instanceof Damageable damageable){

            int damage =  damageable.getDamage();
            int max = event.getItem().getType().getMaxDurability();
            if (max <= 1000){
                return;
            }
            int result = max - damage;
            if(result <= 400){

                Component message = Component.text("[警告]").color(NamedTextColor.DARK_RED).append(Component.text("§l残り耐久値： ").append(Component.text(result).color(NamedTextColor.RED).append(Component.text("/").color(NamedTextColor.GRAY).append(Component.text(max).color(NamedTextColor.WHITE)))));
                player.sendActionBar(message);
                player.playSound(event.getPlayer().getLocation(), Sound.BLOCK_ANVIL_PLACE, 1, 1);
            }

        }
    }



    public boolean isPlayerRealOnGround(Player player) {

        BoundingBox box = player.getBoundingBox();

        BoundingBox groundCheckArea = new BoundingBox(
                box.getMinX(), box.getMinY() - 0.01, box.getMinZ(),
                box.getMaxX(), box.getMinY(), box.getMaxZ()
        );

        int minX = (int) Math.floor(groundCheckArea.getMinX());
        int maxX = (int) Math.floor(groundCheckArea.getMaxX());
        int minY = (int) Math.floor(groundCheckArea.getMinY());
        int maxY = (int) Math.floor(groundCheckArea.getMaxY());
        int minZ = (int) Math.floor(groundCheckArea.getMinZ());
        int maxZ = (int) Math.floor(groundCheckArea.getMaxZ());

        for (int x = minX; x <= maxX; x++) {

            for (int y = minY; y <= maxY; y++) {

                for (int z = minZ; z <= maxZ; z++) {

                    Block block = player.getWorld().getBlockAt(x, y, z);

                    if (block.getType().isSolid()) {

                        if (groundCheckArea.overlaps(block.getBoundingBox())) {
                            return true;
                        }


                    }

                }

            }

        }


        return false; // 空中にいると判定された場合
    }




    /**
     * 指定したターゲットプレイヤーのアシストデータに関する情報を実行者に開かせます
     * 実行者とターゲットが同じ場合はtargetはnullを渡す
     * @param sender 実行者
     * @param target ターゲット
     */
    public void openAssistGUI(Player sender , OfflinePlayer target){

        boolean isSelf = (target == null);
        OfflinePlayer actualTarget = isSelf ? sender : target;

        UUID targetUUID = actualTarget.getUniqueId();

        File playerFile = new File(plugin.getDataFolder(), "players/" + targetUUID + ".yml");
        FileConfiguration config = plugin.getConfig();

        // 対象プレイヤーのデータファイルが無ければ処理停止
        if (!playerFile.exists()) {

            String targetName = actualTarget.getName() != null ? actualTarget.getName() : "指定されたプレイヤー";

            sender.sendMessage(MiniCashShigenAssist.getMessage(
                    Component.text(targetName + "というプレイヤーデータは存在しません", NamedTextColor.RED)
            ));

            return;
        }


        Component title = Component.text("資源アシスト" , NamedTextColor.DARK_GREEN).decorate(TextDecoration.BOLD);

        if (target != null){

            title = Component.text(actualTarget.getName(), NamedTextColor.GOLD).append(
                    Component.text("の", NamedTextColor.WHITE).append(
                            Component.text("資源アシスト" , NamedTextColor.DARK_GREEN).decorate(TextDecoration.BOLD)
                    )
            );

        }


        FileConfiguration playerConfig = playersConfigs.get(targetUUID);
        if (playerConfig == null) {
            playerConfig = YamlConfiguration.loadConfiguration(playerFile);
        }


        Inventory inventory = Bukkit.createInventory(new AssistGUIHolder(targetUUID),9, title);

        boolean serverNightVision = config.getBoolean("night_vision");
        boolean serverDurability = config.getBoolean("Durability_value");
        boolean serverElytra = config.getBoolean("elytra");

        boolean nightVision = config.getBoolean("night_vision") && playerConfig.getBoolean("night_vision");
        boolean durabilityValue = config.getBoolean("Durability_value") && playerConfig.getBoolean("Durability_value");
        boolean elytra = config.getBoolean("elytra") && playerConfig.getBoolean("elytra");

        inventory.setItem(1, createToggleItem("暗視",serverNightVision, nightVision));
        inventory.setItem(3, createToggleItem("耐久値警告",serverDurability ,durabilityValue));
        inventory.setItem(5, createToggleItem("エリトラ補助",serverElytra, elytra));

        sender.openInventory(inventory);

    }


    private ItemStack createToggleItem(String featureName,boolean isServerEnabled , boolean isEnabled) {

        if (!isServerEnabled) {

            ItemStack item = new ItemStack(Material.IRON_BARS);

            ItemMeta itemMeta = item.getItemMeta();
            itemMeta.displayName(Component.text(featureName + "(機能停止中)", NamedTextColor.GRAY));

            item.setItemMeta(itemMeta);

            return item;

        }


        ItemStack item = new ItemStack(isEnabled ? Material.EMERALD_BLOCK : Material.REDSTONE_BLOCK);

        ItemMeta itemMeta = item.getItemMeta();

        if (isEnabled) {
            itemMeta.displayName(Component.text(featureName + "ON状態", NamedTextColor.GREEN));
        } else {
            itemMeta.displayName(Component.text(featureName + "OFF状態", NamedTextColor.DARK_RED));
        }

        item.setItemMeta(itemMeta);

        return item;

    }


}
