package wiki.minecraft.heywiki.entrypoint;

import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import wiki.minecraft.heywiki.wiki.WikiPage;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class HeyWikiDebugEntry implements DebugScreenEntry {

    @Override
    public void display(@NonNull DebugScreenDisplayer displayer, @Nullable Level level, @Nullable LevelChunk clientChunk,
                        @Nullable LevelChunk serverChunk) {
        var target = Raycast.raycast();
        if (target == null) {
            displayer.addFactToGroup(DebugGroups.MISC, "heywiki", fact -> fact.value("null"));
            return;
        }
        var page = WikiPage.fromTarget(target);
        if (page == null) {
            displayer.addFactToGroup(DebugGroups.MISC, "heywiki", fact -> fact.value("null"));
            return;
        }
        displayer.addFactToGroup(
                DebugGroups.MISC,
                "heywiki",
                fact -> fact.value(URLDecoder.decode(page.getUri().toString(), StandardCharsets.UTF_8)));
    }

}
