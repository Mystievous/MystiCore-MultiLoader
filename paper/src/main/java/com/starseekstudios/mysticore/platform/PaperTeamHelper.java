package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.CollisionRule;
import com.starseekstudios.mysticore.platform.services.ITeamHelper;
import com.starseekstudios.mysticore.platform.services.Visibility;
import com.starseekstudios.mysticore.platform.util.TeamWrapper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class PaperTeamHelper implements ITeamHelper {

    private Scoreboard getScoreboard() {
        return Bukkit.getScoreboardManager().getMainScoreboard();
    }

    @Override
    public TeamWrapper createTeam(String name) {
        Team team = getScoreboard().registerNewTeam(name);
        return TeamWrapper.of(team);
    }

    @Override
    public TeamWrapper getOrCreateTeam(String name) {
        Scoreboard scoreboard = getScoreboard();
        Team team = scoreboard.getTeam(name);
        if (team == null) {
            team = scoreboard.registerNewTeam(name);
        }
        return TeamWrapper.of(team);
    }

    @Override
    public Optional<TeamWrapper> getTeam(String name) {
        return Optional.ofNullable(getScoreboard().getTeam(name)).map(TeamWrapper::of);
    }

    @Override
    public Collection<TeamWrapper> getTeams() {
        return getScoreboard().getTeams()
                .stream()
                .map(team -> TeamWrapper.of((Object) team))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<TeamWrapper> getPlayerTeam(String playerName) {
        return Optional.ofNullable(getScoreboard().getEntryTeam(playerName)).map(TeamWrapper::of);
    }

    @Override
    public void removeTeam(Object nativeTeam) {
        ((Team) nativeTeam).unregister();
    }

    @Override
    public String getName(Object nativeTeam) {
        return ((Team) nativeTeam).getName();
    }

    @Override
    public Component getDisplayName(Object nativeTeam) {
        return ((Team) nativeTeam).displayName();
    }

    @Override
    public void setDisplayName(Object nativeTeam, Component displayName) {
        ((Team) nativeTeam).displayName(displayName);
    }

    @Override
    public NamedTextColor getColor(Object nativeTeam) {
        TextColor color = ((Team) nativeTeam).color();
        if (color instanceof NamedTextColor named) {
            return named;
        }
        return NamedTextColor.WHITE;
    }

    @Override
    public void setColor(Object nativeTeam, NamedTextColor color) {
        ((Team) nativeTeam).color(color);
    }

    @Override
    public Component getPrefix(Object nativeTeam) {
        return ((Team) nativeTeam).prefix();
    }

    @Override
    public void setPrefix(Object nativeTeam, Component prefix) {
        ((Team) nativeTeam).prefix(prefix);
    }

    @Override
    public Component getSuffix(Object nativeTeam) {
        return ((Team) nativeTeam).suffix();
    }

    @Override
    public void setSuffix(Object nativeTeam, Component suffix) {
        ((Team) nativeTeam).suffix(suffix);
    }

    @Override
    public boolean isAllowFriendlyFire(Object nativeTeam) {
        return ((Team) nativeTeam).allowFriendlyFire();
    }

    @Override
    public void setAllowFriendlyFire(Object nativeTeam, boolean allow) {
        ((Team) nativeTeam).setAllowFriendlyFire(allow);
    }

    @Override
    public boolean canSeeFriendlyInvisibles(Object nativeTeam) {
        return ((Team) nativeTeam).canSeeFriendlyInvisibles();
    }

    @Override
    public void setCanSeeFriendlyInvisibles(Object nativeTeam, boolean canSee) {
        ((Team) nativeTeam).setCanSeeFriendlyInvisibles(canSee);
    }

    @Override
    public Visibility getNameTagVisibility(Object nativeTeam) {
        Team team = (Team) nativeTeam;
        return fromOptionStatus(team.getOption(Team.Option.NAME_TAG_VISIBILITY));
    }

    @Override
    public void setNameTagVisibility(Object nativeTeam, Visibility visibility) {
        ((Team) nativeTeam).setOption(Team.Option.NAME_TAG_VISIBILITY, toOptionStatus(visibility));
    }

    @Override
    public CollisionRule getCollisionRule(Object nativeTeam) {
        Team team = (Team) nativeTeam;
        return fromCollisionOptionStatus(team.getOption(Team.Option.COLLISION_RULE));
    }

    @Override
    public void setCollisionRule(Object nativeTeam, CollisionRule rule) {
        ((Team) nativeTeam).setOption(Team.Option.COLLISION_RULE, toCollisionOptionStatus(rule));
    }

    @Override
    public void addMember(Object nativeTeam, String playerName) {
        ((Team) nativeTeam).addEntry(playerName);
    }

    @Override
    public void removeMember(Object nativeTeam, String playerName) {
        ((Team) nativeTeam).removeEntry(playerName);
    }

    @Override
    public boolean hasMember(Object nativeTeam, String playerName) {
        return ((Team) nativeTeam).hasEntry(playerName);
    }

    @Override
    public Set<String> getMembers(Object nativeTeam) {
        return ((Team) nativeTeam).getEntries();
    }

    @Override
    public int getSize(Object nativeTeam) {
        return ((Team) nativeTeam).getSize();
    }

    // --- Visibility conversion ---

    private static Team.OptionStatus toOptionStatus(Visibility visibility) {
        return switch (visibility) {
            case ALWAYS -> Team.OptionStatus.ALWAYS;
            case NEVER -> Team.OptionStatus.NEVER;
            case HIDE_FOR_OTHER_TEAMS -> Team.OptionStatus.FOR_OWN_TEAM;
            case HIDE_FOR_OWN_TEAM -> Team.OptionStatus.FOR_OTHER_TEAMS;
        };
    }

    private static Visibility fromOptionStatus(Team.OptionStatus status) {
        return switch (status) {
            case ALWAYS -> Visibility.ALWAYS;
            case NEVER -> Visibility.NEVER;
            case FOR_OWN_TEAM -> Visibility.HIDE_FOR_OTHER_TEAMS;
            case FOR_OTHER_TEAMS -> Visibility.HIDE_FOR_OWN_TEAM;
        };
    }

    // --- CollisionRule conversion ---

    private static Team.OptionStatus toCollisionOptionStatus(CollisionRule rule) {
        return switch (rule) {
            case ALWAYS -> Team.OptionStatus.ALWAYS;
            case NEVER -> Team.OptionStatus.NEVER;
            case PUSH_OTHER_TEAMS -> Team.OptionStatus.FOR_OWN_TEAM;
            case PUSH_OWN_TEAM -> Team.OptionStatus.FOR_OTHER_TEAMS;
        };
    }

    private static CollisionRule fromCollisionOptionStatus(Team.OptionStatus status) {
        return switch (status) {
            case ALWAYS -> CollisionRule.ALWAYS;
            case NEVER -> CollisionRule.NEVER;
            case FOR_OWN_TEAM -> CollisionRule.PUSH_OTHER_TEAMS;
            case FOR_OTHER_TEAMS -> CollisionRule.PUSH_OWN_TEAM;
        };
    }
}
