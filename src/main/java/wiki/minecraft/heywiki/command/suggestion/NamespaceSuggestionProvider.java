package wiki.minecraft.heywiki.command.suggestion;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import wiki.minecraft.heywiki.HeyWikiClient;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class NamespaceSuggestionProvider implements SerializableCustomSuggestion {
    public static final NamespaceSuggestionProvider INSTANCE = new NamespaceSuggestionProvider(true);
    public static final NamespaceSuggestionProvider WITHOUT_COLON = new NamespaceSuggestionProvider(false);
    public static final SerializableCustomSuggestion.Type<NamespaceSuggestionProvider> TYPE =
            SerializableCustomSuggestion.singletonType(INSTANCE);
    public static final SerializableCustomSuggestion.Type<NamespaceSuggestionProvider> WITHOUT_COLON_TYPE =
            SerializableCustomSuggestion.singletonType(WITHOUT_COLON);

    private static final HeyWikiClient MOD = HeyWikiClient.getInstance();
    private static final Minecraft CLIENT = Minecraft.getInstance();
    private final boolean colon;

    private NamespaceSuggestionProvider(boolean colon) {
        this.colon = colon;
    }

    public static SuggestionProvider<SuggestionContext> suggestion() {
        return INSTANCE.toBrigadier();
    }

    public static SuggestionProvider<SuggestionContext> suggestionWithoutColon() {
        return WITHOUT_COLON.toBrigadier();
    }

    @Override
    public SerializableCustomSuggestion.Type<NamespaceSuggestionProvider> type() {
        return this.colon ? TYPE : WITHOUT_COLON_TYPE;
    }

    @Override
    public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context,
                                                   SuggestionsBuilder builder) {
        Set<String> namespaces = CLIENT.getResourceManager().getNamespaces();
        Set<String> availableNamespaces = MOD.familyManager().getAvailableNamespaces();

        Stream<String> intersect = namespaces.stream().filter(availableNamespaces::contains);

        if (this.colon) return SuggestionContext.suggest(intersect.map(ns -> ns + ":"), builder);
        return SuggestionContext.suggest(intersect, builder);
    }
}
