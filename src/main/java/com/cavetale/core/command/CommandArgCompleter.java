package com.cavetale.core.command;

import com.cavetale.core.connect.Connect;
import com.cavetale.core.playercache.PlayerCache;
import io.papermc.paper.registry.RegistryKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.DoublePredicate;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.LongPredicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import static io.papermc.paper.registry.RegistryAccess.registryAccess;
import static net.kyori.adventure.text.serializer.gson.GsonComponentSerializer.gson;

@FunctionalInterface
public interface CommandArgCompleter {
    /**
     * Produce a list of possible completions for the command line argument.
     * @param context the context
     * @param node the originating node
     * @param args the remaining command line arguments
     */
    List<String> complete(CommandContext context, CommandNode node, String arg);

    CommandArgCompleter EMPTY = new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                return List.of();
            }
        };

    CommandArgCompleter REPEAT = new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                throw new IllegalStateException("REPEAT::complete was called!");
            }
        };

    static CommandArgCompleter list(final List<String> args) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                return args.stream()
                    .filter(it -> it.contains(arg))
                    .collect(Collectors.toList());
            }
        };
    }

    static CommandArgCompleter list(final String... args) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                return Stream.of(args)
                    .filter(it -> it.contains(arg))
                    .collect(Collectors.toList());
            }
        };
    }

    static CommandArgCompleter ignoreCaseList(final List<String> args) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                String lower = arg.toLowerCase();
                return args.stream()
                    .filter(it -> it.toLowerCase().contains(lower))
                    .collect(Collectors.toList());
            }
        };
    }

    static <E extends Enum> CommandArgCompleter enumList(final Class<E> clazz, Function<E, String> translator) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                List<String> result = new ArrayList<>();
                for (E e : clazz.getEnumConstants()) {
                    String name = translator.apply(e);
                    if (name.contains(arg)) {
                        result.add(name);
                    }
                }
                return result;
            }
        };
    }

    static <E extends Enum> CommandArgCompleter enumList(final Class<E> clazz) {
        return enumList(clazz, Enum::name);
    }

    static <E extends Enum> CommandArgCompleter enumLowerList(final Class<E> clazz) {
        return enumList(clazz, e -> e.name().toLowerCase());
    }

    static <T extends Keyed> CommandArgCompleter keyedLowerList(RegistryKey<T> registryKey) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                List<String> result = new ArrayList<>();
                final String lower = arg.toLowerCase();
                for (Keyed it : registryAccess().getRegistry(registryKey)) {
                    final String name = it.getKey().getKey();
                    if (name.contains(lower)) {
                        result.add(name);
                    }
                }
                return result;
            }
        };
    }

    static CommandArgCompleter supplyStream(final Supplier<Stream<String>> streamSupplier) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                return streamSupplier.get()
                    .filter(a -> a.contains(arg))
                    .collect(Collectors.toList());
            }
        };
    }

    static CommandArgCompleter supplyList(final Supplier<List<String>> listSupplier) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                List<String> result = new ArrayList<>();
                for (String it : listSupplier.get()) {
                    if (it.contains(arg)) {
                        result.add(it);
                    }
                }
                return result;
            }
        };
    }

    static CommandArgCompleter supplyIgnoreCaseList(final Supplier<List<String>> listSupplier) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                List<String> result = new ArrayList<>();
                String lower = arg.toLowerCase();
                for (String it : listSupplier.get()) {
                    if (lower.isEmpty() || it.toLowerCase().contains(lower)) {
                        result.add(it);
                    }
                }
                return result;
            }
        };
    }

    static CommandArgCompleter produceList(final Function<String[], List<String>> listFunction) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                final String lower = arg.toLowerCase();
                final List<String> result = new ArrayList<>();
                for (String it : listFunction.apply(context.getArgs())) {
                    if (it.toLowerCase().contains(lower)) {
                        result.add(it);
                    }
                }
                return result;
            }
        };
    }

    static CommandArgCompleter producePlayerList(final BiFunction<Player, String[], List<String>> listFunction) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                if (!context.isPlayer()) return List.of();
                final String lower = arg.toLowerCase();
                final List<String> result = new ArrayList<>();
                for (String it : listFunction.apply(context.getPlayer(), context.getArgs())) {
                    if (it.toLowerCase().contains(lower)) {
                        result.add(it);
                    }
                }
                return result;
            }
        };
    }

    static CommandArgCompleter producePlayerList(final Function<Player, List<String>> listFunction) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                if (!context.isPlayer()) return List.of();
                final String lower = arg.toLowerCase();
                final List<String> result = new ArrayList<>();
                for (String it : listFunction.apply(context.getPlayer())) {
                    if (it.toLowerCase().contains(lower)) {
                        result.add(it);
                    }
                }
                return result;
            }
        };
    }

    CommandArgCompleter INTEGER = integer(i -> true);

    static CommandArgCompleter integer(final IntPredicate validator) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                if (arg.isEmpty()) {
                    ArrayList<String> result = new ArrayList<>();
                    for (int i : List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9,
                                         -1, -2, -3, -4, -5, -6, -7, -8, -9)) {
                        if (validator.test(i)) result.add("" + i);
                    }
                    return result;
                }
                final int input;
                try {
                    input = Integer.parseInt(arg);
                } catch (NumberFormatException nfe) {
                    return List.of();
                }
                if (!validator.test(input)) return List.of();
                ArrayList<String> result = new ArrayList<>();
                result.add("" + input);
                for (int i : List.of(10, 100, 1000)) {
                    int value = input * i;
                    if (validator.test(value)) result.add("" + value);
                }
                return result;
            }
        };
    }

    CommandArgCompleter LONG = longs(l -> true);

    static CommandArgCompleter longs(final LongPredicate validator) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                try {
                    long input = Long.parseLong(arg);
                    return validator.test(input)
                        ? List.of("" + input)
                        : List.of();
                } catch (NumberFormatException nfe) {
                    return List.of();
                }
            }
        };
    }

    CommandArgCompleter DOUBLE = doubles(d -> true);

    static CommandArgCompleter doubles(final DoublePredicate validator) {
        return new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                try {
                    double input = Double.parseDouble(arg);
                    if (Double.isNaN(input) || Double.isInfinite(input)) {
                        return List.of();
                    }
                    return validator.test(input)
                        ? List.of("" + input)
                        : List.of();
                } catch (NumberFormatException nfe) {
                    return List.of();
                }
            }
        };
    }

    CommandArgCompleter BOOLEAN = new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                List<String> result = new ArrayList<>(2);
                for (String it : List.of("true", "false")) {
                    if (it.contains(arg.toLowerCase())) {
                        result.add(it);
                    }
                }
                return result;
            }
        };

    CommandArgCompleter ONLINE_PLAYERS = new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                final List<RemotePlayer> players = Connect.get().getRemotePlayers();
                if (players.isEmpty()) return List.of();
                final String lower = arg.toLowerCase();
                final List<String> result = new ArrayList<>(players.size());
                for (RemotePlayer it : players) {
                    if (it.getName().toLowerCase().contains(lower)) {
                        result.add(it.getName());
                    }
                }
                return result;
            }
        };

    CommandArgCompleter PLAYER_CACHE = new CommandArgCompleter() {
            @Override
            public List<String> complete(CommandContext context, CommandNode node, String arg) {
                return PlayerCache.completeNames(arg);
            }
        };

    CommandArgCompleter NULL = ONLINE_PLAYERS;

    static int requireInt(String arg, IntPredicate validator) {
        final int input;
        try {
            input = Integer.parseInt(arg);
        } catch (NumberFormatException nfe) {
            throw new CommandWarn("Number expected: " + arg);
        }
        if (!validator.test(input)) {
            throw new CommandWarn("Invalid number: " + arg);
        }
        return input;
    }

    static int requireInt(String arg) {
        return requireInt(arg, i -> true);
    }

    static long requireLong(String arg, LongPredicate validator) {
        final long input;
        try {
            input = Long.parseLong(arg);
        } catch (NumberFormatException nfe) {
            throw new CommandWarn("Number expected: " + arg);
        }
        if (!validator.test(input)) {
            throw new CommandWarn("Invalid number: " + arg);
        }
        return input;
    }

    static long requireLong(String arg) {
        return requireLong(arg, i -> true);
    }

    static double requireDouble(String arg, DoublePredicate validator) {
        final double input;
        try {
            input = Double.parseDouble(arg);
        } catch (NumberFormatException nfe) {
            throw new CommandWarn("Number expected: " + arg);
        }
        if (Double.isNaN(input) || Double.isInfinite(input)) {
            throw new CommandWarn("Invalid number: " + arg);
        }
        if (!validator.test(input)) {
            throw new CommandWarn("Invalid number: " + arg);
        }
        return input;
    }

    static double requireDouble(String arg) {
        return requireDouble(arg, i -> true);
    }

    static boolean requireBoolean(String arg) {
        switch (arg.toLowerCase()) {
        case "true":
        case "on":
        case "yes":
            return true;
        case "false":
        case "off":
        case "no":
            return false;
        default: throw new CommandWarn("True or false expected: " + arg);
        }
    }

    static <E extends Enum<E>> E requireEnum(Class<E> enumClass, String arg) {
        try {
            return Enum.valueOf(enumClass, arg.toUpperCase());
        } catch (IllegalArgumentException iae) {
            throw new CommandWarn(enumClass.getSimpleName() + " expected: " + arg);
        }
    }

    static <T extends Keyed> T requireKeyed(Class<T> keyedClass, RegistryKey<T> registryKey, String arg) {
        final NamespacedKey key = NamespacedKey.fromString(arg); // defaults to 'minecraft:arg'
        final T result = registryAccess().getRegistry(registryKey).get(key);
        if (result == null) {
            throw new CommandWarn(keyedClass.getSimpleName() + " expected: " + arg);
        }
        return result;
    }

    static Player requirePlayer(String arg) {
        Player player = Bukkit.getPlayerExact(arg);
        if (player == null) throw new CommandWarn("Player not found: " + arg);
        return player;
    }

    static PlayerCache requirePlayerCache(String arg) {
        PlayerCache player = PlayerCache.forName(arg);
        if (player == null) throw new CommandWarn("Player not found: " + arg);
        return player;
    }

    static RemotePlayer requireRemotePlayer(String arg) {
        RemotePlayer player = Connect.get().getRemotePlayer(arg);
        if (player == null) throw new CommandWarn("Player not found: " + arg);
        return player;
    }

    static Component requireComponent(String arg) {
        try {
            return gson().deserialize(arg);
        } catch (Exception e) {
            throw new CommandWarn("Component expected: " + arg);
        }
    }
}
