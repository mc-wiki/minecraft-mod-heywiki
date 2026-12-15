package wiki.minecraft.heywiki.command.suggestion;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import wiki.minecraft.heywiki.HeyWikiClient;
import wiki.minecraft.heywiki.wiki.WikiIndividual;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class NSPageCombinedSuggestionProvider implements SerializableCustomSuggestion {
    public static final NSPageCombinedSuggestionProvider INSTANCE = new NSPageCombinedSuggestionProvider();
    public static final SerializableCustomSuggestion.Type<NSPageCombinedSuggestionProvider> TYPE =
            SerializableCustomSuggestion.singletonType(INSTANCE);

    private static final HeyWikiClient MOD = HeyWikiClient.getInstance();

    private NSPageCombinedSuggestionProvider() {
    }

    public static SuggestionProvider<SuggestionContext> suggestion() {
        return INSTANCE.toBrigadier();
    }

    @Override
    public SerializableCustomSuggestion.Type<NSPageCombinedSuggestionProvider> type() {
        return TYPE;
    }

    @Override
    public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context,
                                                   SuggestionsBuilder builder) {
        builder.restart();
        String remaining = builder.getRemaining();
        WikiIndividual wiki = MOD.familyManager().activeWikis().get("minecraft");
        if (wiki == null) return NamespaceSuggestionProvider.INSTANCE.generate(context, builder);
        String apiUrl = wiki.mwApiUrl().orElse(null);
        if (apiUrl == null) return NamespaceSuggestionProvider.INSTANCE.generate(context, builder);

        if (!remaining.contains(":")) {
            return new PageNameSuggestionProvider(() -> URI.create(apiUrl))
                    .generate(context, builder)
                    .thenApplyAsync(suggestions -> {
                        List<Suggestion> list = NamespaceSuggestionProvider.INSTANCE.generate(context, builder)
                                                                                 .join().getList();
                        list.addAll(suggestions.getList());
                        return new Suggestions(StringRange.at(builder.getStart()), list);
                    });
        }

        String[] split = remaining.split(":", 2);
        if (MOD.familyManager().getAvailableNamespaces().contains(split[0])) {
            SuggestionsBuilder fakeBuilder = new SuggestionsBuilder(builder.getInput(),
                                                                    builder.getStart() + split[0].length() + 1);
            return new PageNameSuggestionProvider(() -> URI.create(apiUrl))
                    .generate(context, fakeBuilder);
        }

        return NamespaceSuggestionProvider.INSTANCE.generate(context, builder);
    }
}
