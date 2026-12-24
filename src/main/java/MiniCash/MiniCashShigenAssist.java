package MiniCash;

import MiniCash.commands.AssistCommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class MiniCashShigenAssist extends JavaPlugin {


    @Override
    public void onEnable() {
        // Plugin startup logic
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        Model model = new Model(this);
        Listener listener = new Listener(this, model);

        registerCommand("assist", "アシストGUIを開くコマンド",List.of("minerassist"), new AssistCommand(listener));
        getServer().getPluginManager().registerEvents(listener, this);

        saveDefaultConfig();

        listener.loadConfigs();

        model.nightVision();
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public static Component getMessage(Component message){
        return Component.text("[").color(NamedTextColor.WHITE).append(Component.text("Assist").color(NamedTextColor.GREEN).append(Component.text("]").color(NamedTextColor.WHITE)
                .append(message)
        ));
    }



}
