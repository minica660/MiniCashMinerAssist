package MiniCash.commands;

import MiniCash.Listener;
import MiniCash.MiniCashShigenAssist;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class AssistCommand implements BasicCommand {

    private final Listener listener;

    public AssistCommand(Listener listener){
        this.listener = listener;
    }

    @Override
    public void execute(CommandSourceStack commandSourceStack, String[] args) {

        if (!(commandSourceStack.getExecutor() instanceof Player player)){
            commandSourceStack.getSender().sendMessage(MiniCashShigenAssist.getMessage(
                    Component.text("このコマンドはプレイヤーのみ実行可能です", NamedTextColor.RED)
            ));

            return;
        }

        if (args.length == 1) {

            if (!player.hasPermission("mshigenassist.commands.admin")){

                player.sendMessage(MiniCashShigenAssist.getMessage(
                        Component.text("コマンドの入力形式が正しくありません" , NamedTextColor.RED)
                ));

                return;
            }

            String targetName = args[0];

            OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);

            listener.openAssistGUI(player, target);

            return;
        }

        listener.openAssistGUI(player,null);


    }

    @Override
    public Collection<String> suggest(CommandSourceStack commandSourceStack, String[] args) {

        if (!commandSourceStack.getSender().hasPermission("mshigenassist.commands.admin")) {
            return Collections.emptyList();
        }

        if (args.length <= 1) {

            List<String> onlineNames = new ArrayList<>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                onlineNames.add(player.getName());
            }

            if (args.length == 0) {
                return onlineNames;
            }

            return StringUtil.copyPartialMatches(args[0], onlineNames, new ArrayList<>());
        }

        return Collections.emptyList();
    }

    @Override
    public @Nullable String permission() {
        return "mshigenassist.commands.assist";
    }
}
