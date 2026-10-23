package pewdoloco.telepoint;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * /telepoint <имя> [игроки]  — телепорт к точке
 * /telepoint list            — список (клик по имени — телепорт)
 * /telepoint set <имя>       — поставить/переставить точку здесь
 * /telepoint delete <имя>    — удалить точку; delete all — все точки
 * /telepoint back            — вернуться туда, откуда телепортировались последний раз
 * Только для операторов (уровень прав 2).
 */
public final class TelepointCommand {
    private static final Set<String> RESERVED = Set.of("list", "set", "delete", "back", "all");
    private static final Map<UUID, PointStore.Point> BACK = new HashMap<>();

    private static final SuggestionProvider<CommandSourceStack> NAMES = (ctx, b) ->
            SharedSuggestionProvider.suggest(PointStore.get(ctx.getSource().getServer()).all().keySet(), b);

    private TelepointCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("telepoint").requires(s -> s.hasPermission(2))
                .then(Commands.literal("list").executes(TelepointCommand::list))
                .then(Commands.literal("back").executes(TelepointCommand::back))
                .then(Commands.literal("set").then(Commands.argument("name", StringArgumentType.word()).executes(TelepointCommand::set)))
                .then(Commands.literal("delete")
                        .then(Commands.literal("all").executes(TelepointCommand::deleteAll))
                        .then(Commands.argument("name", StringArgumentType.word()).suggests(NAMES).executes(TelepointCommand::delete)))
                .then(Commands.argument("name", StringArgumentType.word()).suggests(NAMES)
                        .executes(c -> go(c, List.of(c.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(c -> go(c, EntityArgument.getPlayers(c, "targets"))))));
    }

    private static int set(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        String name = StringArgumentType.getString(c, "name");
        if (RESERVED.contains(name.toLowerCase())) {
            c.getSource().sendFailure(Component.literal("Имя «" + name + "» занято командой — выберите другое."));
            return 0;
        }
        PointStore store = PointStore.get(c.getSource().getServer());
        boolean existed = store.find(name) != null;
        PointStore.Point pt = here(p, name);
        store.put(pt);
        c.getSource().sendSuccess(() -> Component.literal(existed ? "Точка переставлена: " : "Точка создана: ")
                .append(Component.literal(name).withStyle(ChatFormatting.GOLD))
                .append(Component.literal(" " + coords(pt)).withStyle(ChatFormatting.GRAY)), true);
        return 1;
    }

    private static int go(CommandContext<CommandSourceStack> c, Collection<ServerPlayer> players) {
        String name = StringArgumentType.getString(c, "name");
        PointStore.Point pt = PointStore.get(c.getSource().getServer()).find(name);
        if (pt == null) {
            c.getSource().sendFailure(Component.literal("Нет точки «" + name + "». Список: /telepoint list"));
            return 0;
        }
        ServerLevel level = c.getSource().getServer().getLevel(pt.dimension());
        if (level == null) {
            c.getSource().sendFailure(Component.literal("Измерение точки недоступно: " + pt.dimension().location()));
            return 0;
        }
        for (ServerPlayer p : players) {
            BACK.put(p.getUUID(), here(p, "back"));
            p.teleportTo(level, pt.x(), pt.y(), pt.z(), pt.yaw(), pt.pitch());
        }
        int n = players.size();
        c.getSource().sendSuccess(() -> Component.literal(n == 1 ? "Телепорт к точке " : "Телепортировано игроков: " + n + " → ")
                .append(Component.literal(pt.name()).withStyle(ChatFormatting.GOLD)), false);
        return n;
    }

    private static int back(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        PointStore.Point pt = BACK.get(p.getUUID());
        ServerLevel level = pt == null ? null : c.getSource().getServer().getLevel(pt.dimension());
        if (level == null) {
            c.getSource().sendFailure(Component.literal("Некуда возвращаться: телепортов через /telepoint ещё не было."));
            return 0;
        }
        BACK.put(p.getUUID(), here(p, "back"));
        p.teleportTo(level, pt.x(), pt.y(), pt.z(), pt.yaw(), pt.pitch());
        c.getSource().sendSuccess(() -> Component.literal("Возврат на прежнее место."), false);
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> c) {
        Map<String, PointStore.Point> all = PointStore.get(c.getSource().getServer()).all();
        if (all.isEmpty()) {
            c.getSource().sendSuccess(() -> Component.literal("Точек пока нет. Создать: /telepoint set <имя>"), false);
            return 0;
        }
        MutableComponent msg = Component.literal("Точки (" + all.size() + "), нажмите на имя для телепорта:");
        for (PointStore.Point pt : all.values()) {
            msg.append(Component.literal("\n • "))
                    .append(Component.literal(pt.name()).withStyle(s -> s.withColor(ChatFormatting.GOLD).withUnderlined(true)
                            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/telepoint " + pt.name()))
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Телепорт к " + pt.name())))))
                    .append(Component.literal("  " + coords(pt)).withStyle(ChatFormatting.GRAY));
        }
        c.getSource().sendSuccess(() -> msg, false);
        return all.size();
    }

    private static int delete(CommandContext<CommandSourceStack> c) {
        String name = StringArgumentType.getString(c, "name");
        if (!PointStore.get(c.getSource().getServer()).remove(name)) {
            c.getSource().sendFailure(Component.literal("Нет точки «" + name + "»."));
            return 0;
        }
        c.getSource().sendSuccess(() -> Component.literal("Точка удалена: " + name), true);
        return 1;
    }

    private static int deleteAll(CommandContext<CommandSourceStack> c) {
        int n = PointStore.get(c.getSource().getServer()).clear();
        c.getSource().sendSuccess(() -> Component.literal("Удалены все точки: " + n), true);
        return n;
    }

    private static PointStore.Point here(ServerPlayer p, String name) {
        return new PointStore.Point(name, p.level().dimension(), p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getXRot());
    }

    private static String coords(PointStore.Point pt) {
        return String.format("[%s %d %d %d]", pt.dimension().location().getPath(),
                (int) Math.floor(pt.x()), (int) Math.floor(pt.y()), (int) Math.floor(pt.z()));
    }
}
