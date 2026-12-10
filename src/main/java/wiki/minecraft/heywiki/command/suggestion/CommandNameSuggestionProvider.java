package wiki.minecraft.heywiki.command.suggestion;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.suggestions.SuggestionContext;
import wiki.minecraft.heywiki.mixin.CommandBoxAccessor;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class CommandNameSuggestionProvider implements SuggestionProvider<SuggestionContext> {
    private static final Minecraft CLIENT = Minecraft.getInstance();

    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<SuggestionContext> context,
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