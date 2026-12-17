package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.TeamWrapper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface ITeamHelper {

    TeamWrapper createTeam(String name);

    TeamWrapper getOrCreateTeam(String name);

    Optional<TeamWrapper> getTeam(String name);

    Collection<TeamWrapper> getTeams();

    Optional<TeamWrapper> getPlayerTeam(String playerName);

    void removeTeam(Object nativeTeam);

    // --- Team properties ---

    String getName(Object nativeTeam);

    Component getDisplayName(Object nativeTeam);

    void setDisplayName(Object nativeTeam, Component displayName);

    NamedTextColor getColor(Object nativeTeam);

    void setColor(Object nativeTeam, NamedTextColor color);

    Component getPrefix(Object nativeTeam);

    void setPrefix(Object nativeTeam, Component prefix);

    Component getSuffix(Object nativeTeam);

    void setSuffix(Object nativeTeam, Component suffix);

    boolean isAllowFriendlyFire(Object nativeTeam);

    void setAllowFriendlyFire(Object nativeTeam, boolean allow);

    boolean canSeeFriendlyInvisibles(Object nativeTeam);

    void setCanSeeFriendlyInvisibles(Object nativeTeam, boolean canSee);

    Visibility getNameTagVisibility(Object nativeTeam);

    void setNameTagVisibility(Object nativeTeam, Visibility visibility);

    CollisionRule getCollisionRule(Object nativeTeam);

    void setCollisionRule(Object nativeTeam, CollisionRule rule);

    void addMember(Object nativeTeam, String playerName);

    void removeMember(Object nativeTeam, String playerName);

    boolean hasMember(Object nativeTeam, String playerName);

    Set<String> getMembers(Object nativeTeam);

    int getSize(Object nativeTeam);
}
