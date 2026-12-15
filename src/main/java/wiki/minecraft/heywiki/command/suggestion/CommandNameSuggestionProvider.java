package wiki.minecraft.heywiki.command.suggestion;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import wiki.minecraft.heywiki.mixin.CommandBoxAccessor;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class CommandNameSuggestionProvider implements SerializableCustomSuggestion {
    public static final CommandNameSuggestionProvider INSTANCE = new CommandNameSuggestionProvider();
    public static final SerializableCustomSuggestion.Type<CommandNameSuggestionProvider> TYPE =
            SerializableCustomSuggestion.singletonType(INSTANCE);

    private static final Minecraft CLIENT = Minecraft.getInstance();

    private CommandNameSuggestionProvider() {
    }

    public static SuggestionProvider<SuggestionContext> suggestion() {
        return INSTANCE.toBrigadier();
    }

    @Override
    public SerializableCustomSuggestion.Type<CommandNameSuggestionProvider> type() {
        return TYPE;
    }

    @Override
    public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context,
                                                   SuggestionsBuilder builder) {
        var connection = CLIENT.getConnection();
        if (connection == null) return CompletableFuture.completedFuture(builder.build());

        var suggestions = connection.commandSuggestions();
        if (suggestions == null) return CompletableFuture.completedFuture(builder.build());

        var dispatcher = ((CommandBoxAccessor) suggestions).heywiki$getDispatcher();
        return SuggestionContext.suggest(getCommands(dispatcher), builder);
    }

    static Set<String> getCommands(CommandDispatcher<?> dispatcher) {
        return dispatcher.getRoot().getChildren().stream().map(CommandNode::getName).collect(Collectors.toSet());
    }
}
