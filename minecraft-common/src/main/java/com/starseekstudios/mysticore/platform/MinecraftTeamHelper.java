package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.MysticoreMinecraft;
import com.starseekstudios.mysticore.platform.services.CollisionRule;
import com.starseekstudios.mysticore.platform.services.ITeamHelper;
import com.starseekstudios.mysticore.platform.services.Visibility;
import com.starseekstudios.mysticore.platform.util.TeamWrapper;
import com.starseekstudios.mysticore.text.Serialize;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.ChatFormatting;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class MinecraftTeamHelper implements ITeamHelper {

    private Scoreboard getScoreboard() {
        return MysticoreMinecraft.getServer().getScoreboard();
    }

    @Override
    public TeamWrapper createTeam(String name) {
        PlayerTeam team = getScoreboard().addPlayerTeam(name);
        return TeamWrapper.of(team);
    }

    @Override
    public TeamWrapper getOrCreateTeam(String name) {
        Scoreboard scoreboard = getScoreboard();
        PlayerTeam team = scoreboard.getPlayerTeam(name);
        if (team == null) {
            team = scoreboard.addPlayerTeam(name);
        }
        return TeamWrapper.of(team);
    }

    @Override
    public Optional<TeamWrapper> getTeam(String name) {
        return Optional.ofNullable(getScoreboard().getPlayerTeam(name)).map(TeamWrapper::of);
    }

    @Override
    public Collection<TeamWrapper> getTeams() {
        return getScoreboard().getPlayerTeams()
                .stream()
                .map(team -> TeamWrapper.of((Object) team))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<TeamWrapper> getPlayerTeam(String playerName) {
        return Optional.ofNullable(getScoreboard().getPlayersTeam(playerName)).map(TeamWrapper::of);
    }

    @Override
    public void removeTeam(Object nativeTeam) {
        getScoreboard().removePlayerTeam((PlayerTeam) nativeTeam);
    }

    @Override
    public String getName(Object nativeTeam) {
        return ((PlayerTeam) nativeTeam).getName();
    }

    @Override
    public Component getDisplayName(Object nativeTeam) {
        return Serialize.toAdventure(((PlayerTeam) nativeTeam).getDisplayName());
    }

    @Override
    public void setDisplayName(Object nativeTeam, Component displayName) {
        ((PlayerTeam) nativeTeam).setDisplayName(Serialize.toMC(displayName));
    }

    @Override
    public NamedTextColor getColor(Object nativeTeam) {
        ChatFormatting formatting = ((PlayerTeam) nativeTeam).getColor();
        return chatFormattingToNamedColor(formatting);
    }

    @Override
    public void setColor(Object nativeTeam, NamedTextColor color) {
        ((PlayerTeam) nativeTeam).setColor(namedColorToChatFormatting(color));
    }

    @Override
    public Component getPrefix(Object nativeTeam) {
        return Serialize.toAdventure(((PlayerTeam) nativeTeam).getPlayerPrefix());
    }

    @Override
    public void setPrefix(Object nativeTeam, Component prefix) {
        ((PlayerTeam) nativeTeam).setPlayerPrefix(Serialize.toMC(prefix));
    }

    @Override
    public Component getSuffix(Object nativeTeam) {
        return Serialize.toAdventure(((PlayerTeam) nativeTeam).getPlayerSuffix());
    }

    @Override
    public void setSuffix(Object nativeTeam, Component suffix) {
        ((PlayerTeam) nativeTeam).setPlayerSuffix(Serialize.toMC(suffix));
    }

    @Override
    public boolean isAllowFriendlyFire(Object nativeTeam) {
        return ((PlayerTeam) nativeTeam).isAllowFriendlyFire();
    }

    @Override
    public void setAllowFriendlyFire(Object nativeTeam, boolean allow) {
        ((PlayerTeam) nativeTeam).setAllowFriendlyFire(allow);
    }

    @Override
    public boolean canSeeFriendlyInvisibles(Object nativeTeam) {
        return ((PlayerTeam) nativeTeam).canSeeFriendlyInvisibles();
    }

    @Override
    public void setCanSeeFriendlyInvisibles(Object nativeTeam, boolean canSee) {
        ((PlayerTeam) nativeTeam).setSeeFriendlyInvisibles(canSee);
    }

    @Override
    public Visibility getNameTagVisibility(Object nativeTeam) {
        return fromVanillaVisibility(((PlayerTeam) nativeTeam).getNameTagVisibility());
    }

    @Override
    public void setNameTagVisibility(Object nativeTeam, Visibility visibility) {
        ((PlayerTeam) nativeTeam).setNameTagVisibility(toVanillaVisibility(visibility));
    }

    @Override
    public CollisionRule getCollisionRule(Object nativeTeam) {
        return fromVanillaCollisionRule(((PlayerTeam) nativeTeam).getCollisionRule());
    }

    @Override
    public void setCollisionRule(Object nativeTeam, CollisionRule rule) {
        ((PlayerTeam) nativeTeam).setCollisionRule(toVanillaCollisionRule(rule));
    }

    @Override
    public void addMember(Object nativeTeam, String playerName) {
        getScoreboard().addPlayerToTeam(playerName, (PlayerTeam) nativeTeam);
    }

    @Override
    public void removeMember(Object nativeTeam, String playerName) {
        getScoreboard().removePlayerFromTeam(playerName, (PlayerTeam) nativeTeam);
    }

    @Override
    public boolean hasMember(Object nativeTeam, String playerName) {
        return ((PlayerTeam) nativeTeam).getPlayers().contains(playerName);
    }

    @Override
    public Set<String> getMembers(Object nativeTeam) {
        return Set.copyOf(((PlayerTeam) nativeTeam).getPlayers());
    }

    @Override
    public int getSize(Object nativeTeam) {
        return ((PlayerTeam) nativeTeam).getPlayers().size();
    }

    // --- Color conversion ---

    private static ChatFormatting namedColorToChatFormatting(NamedTextColor color) {
        ChatFormatting formatting = ChatFormatting.getByName(color.toString());
        return formatting != null ? formatting : ChatFormatting.RESET;
    }

    private static NamedTextColor chatFormattingToNamedColor(ChatFormatting formatting) {
        NamedTextColor color = NamedTextColor.NAMES.value(formatting.getName());
        return color != null ? color : NamedTextColor.WHITE;
    }

    // --- Visibility conversion ---

    private static Team.Visibility toVanillaVisibility(Visibility visibility) {
        return switch (visibility) {
            case ALWAYS -> Team.Visibility.ALWAYS;
            case NEVER -> Team.Visibility.NEVER;
            case HIDE_FOR_OTHER_TEAMS -> Team.Visibility.HIDE_FOR_OTHER_TEAMS;
            case HIDE_FOR_OWN_TEAM -> Team.Visibility.HIDE_FOR_OWN_TEAM;
        };
    }

    private static Visibility fromVanillaVisibility(Team.Visibility visibility) {
        return switch (visibility) {
            case ALWAYS -> Visibility.ALWAYS;
            case NEVER -> Visibility.NEVER;
            case HIDE_FOR_OTHER_TEAMS -> Visibility.HIDE_FOR_OTHER_TEAMS;
            case HIDE_FOR_OWN_TEAM -> Visibility.HIDE_FOR_OWN_TEAM;
        };
    }

    // --- CollisionRule conversion ---

    private static Team.CollisionRule toVanillaCollisionRule(CollisionRule rule) {
        return switch (rule) {
            case ALWAYS -> Team.CollisionRule.ALWAYS;
            case NEVER -> Team.CollisionRule.NEVER;
            case PUSH_OTHER_TEAMS -> Team.CollisionRule.PUSH_OTHER_TEAMS;
            case PUSH_OWN_TEAM -> Team.CollisionRule.PUSH_OWN_TEAM;
        };
    }

    private static CollisionRule fromVanillaCollisionRule(Team.CollisionRule rule) {
        return switch (rule) {
            case ALWAYS -> CollisionRule.ALWAYS;
            case NEVER -> CollisionRule.NEVER;
            case PUSH_OTHER_TEAMS -> CollisionRule.PUSH_OTHER_TEAMS;
            case PUSH_OWN_TEAM -> CollisionRule.PUSH_OWN_TEAM;
        };
    }
}
