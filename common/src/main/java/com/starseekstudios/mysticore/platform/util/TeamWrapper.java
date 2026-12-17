package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.CollisionRule;
import com.starseekstudios.mysticore.platform.services.Visibility;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public class TeamWrapper {

    private final Object nativeTeam;

    private TeamWrapper(Object nativeTeam) {
        this.nativeTeam = nativeTeam;
    }

    // --- Factory methods ---

    public static TeamWrapper of(Object nativeTeam) {
        return new TeamWrapper(nativeTeam);
    }

    public static TeamWrapper create(String name) {
        return Services.TEAM.createTeam(name);
    }

    public static TeamWrapper getOrCreate(String name) {
        return Services.TEAM.getOrCreateTeam(name);
    }

    public static Optional<TeamWrapper> get(String name) {
        return Services.TEAM.getTeam(name);
    }

    public static Collection<TeamWrapper> getAll() {
        return Services.TEAM.getTeams();
    }

    public static Optional<TeamWrapper> getPlayerTeam(String playerName) {
        return Services.TEAM.getPlayerTeam(playerName);
    }

    // --- Getters ---

    public String getName() {
        return Services.TEAM.getName(nativeTeam);
    }

    public Component getDisplayName() {
        return Services.TEAM.getDisplayName(nativeTeam);
    }

    public NamedTextColor getColor() {
        return Services.TEAM.getColor(nativeTeam);
    }

    public Component getPrefix() {
        return Services.TEAM.getPrefix(nativeTeam);
    }

    public Component getSuffix() {
        return Services.TEAM.getSuffix(nativeTeam);
    }

    public boolean isAllowFriendlyFire() {
        return Services.TEAM.isAllowFriendlyFire(nativeTeam);
    }

    public boolean canSeeFriendlyInvisibles() {
        return Services.TEAM.canSeeFriendlyInvisibles(nativeTeam);
    }

    public Visibility getNameTagVisibility() {
        return Services.TEAM.getNameTagVisibility(nativeTeam);
    }

    public CollisionRule getCollisionRule() {
        return Services.TEAM.getCollisionRule(nativeTeam);
    }

    public Set<String> getMembers() {
        return Services.TEAM.getMembers(nativeTeam);
    }

    public int getSize() {
        return Services.TEAM.getSize(nativeTeam);
    }

    public boolean hasMember(String playerName) {
        return Services.TEAM.hasMember(nativeTeam, playerName);
    }

    // --- Fluent setters ---

    public TeamWrapper setDisplayName(Component displayName) {
        Services.TEAM.setDisplayName(nativeTeam, displayName);
        return this;
    }

    public TeamWrapper setColor(NamedTextColor color) {
        Services.TEAM.setColor(nativeTeam, color);
        return this;
    }

    public TeamWrapper setPrefix(Component prefix) {
        Services.TEAM.setPrefix(nativeTeam, prefix);
        return this;
    }

    public TeamWrapper setSuffix(Component suffix) {
        Services.TEAM.setSuffix(nativeTeam, suffix);
        return this;
    }

    public TeamWrapper setAllowFriendlyFire(boolean allow) {
        Services.TEAM.setAllowFriendlyFire(nativeTeam, allow);
        return this;
    }

    public TeamWrapper setCanSeeFriendlyInvisibles(boolean canSee) {
        Services.TEAM.setCanSeeFriendlyInvisibles(nativeTeam, canSee);
        return this;
    }

    public TeamWrapper setNameTagVisibility(Visibility visibility) {
        Services.TEAM.setNameTagVisibility(nativeTeam, visibility);
        return this;
    }

    public TeamWrapper setCollisionRule(CollisionRule rule) {
        Services.TEAM.setCollisionRule(nativeTeam, rule);
        return this;
    }

    public TeamWrapper addMember(String playerName) {
        Services.TEAM.addMember(nativeTeam, playerName);
        return this;
    }

    public TeamWrapper removeMember(String playerName) {
        Services.TEAM.removeMember(nativeTeam, playerName);
        return this;
    }

    // --- Convenience: IPlayerIdentity-based ---

    public TeamWrapper addPlayer(IPlayerIdentity player) {
        return addMember(player.getNameString());
    }

    public TeamWrapper removePlayer(IPlayerIdentity player) {
        return removeMember(player.getNameString());
    }

    public boolean hasPlayer(IPlayerIdentity player) {
        return hasMember(player.getNameString());
    }

    // --- Lifecycle ---

    public void unregister() {
        Services.TEAM.removeTeam(nativeTeam);
    }

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativeTeam;
    }
}
