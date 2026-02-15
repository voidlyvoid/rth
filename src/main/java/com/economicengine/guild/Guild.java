package com.economicengine.guild;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Guild {
    public enum MemberRole {
        MEMBER, REGIONAL_MANAGER, SECURITY_CHIEF, LOGISTICS_DIRECTOR, CFO, CEO, SHAREHOLDER
    }

    private final int id;
    private final String name;
    private final String founderUuid;
    private volatile double treasury;
    private volatile double taxRate;
    private volatile int maxMembers;
    private final Map<String, MemberRole> members;
    private final long createdAt;
    private volatile boolean archived;
    private final Map<String, Double> shares; // UUID -> ownership percentage

    public Guild(int id, String name, String founderUuid) {
        this.id = id;
        this.name = name;
        this.founderUuid = founderUuid;
        this.treasury = 0.0;
        this.taxRate = 0.1;
        this.maxMembers = 50;
        this.members = new ConcurrentHashMap<>();
        this.shares = new ConcurrentHashMap<>();
        this.createdAt = System.currentTimeMillis();
        this.archived = false;

        members.put(founderUuid, MemberRole.CEO);
        shares.put(founderUuid, 100.0); // Founder owns 100%
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getFounderUuid() { return founderUuid; }

    public double getTreasury() { return treasury; }
    public synchronized void addToTreasury(double amount) {
        this.treasury = Math.max(0, treasury + amount);
    }
    public synchronized boolean withdrawFromTreasury(double amount) {
        if (treasury >= amount) {
            treasury -= amount;
            return true;
        }
        return false;
    }

    public double getTaxRate() { return taxRate; }
    public void setTaxRate(double rate) {
        this.taxRate = Math.min(0.50, Math.max(0.0, rate));
    }

    public int getMaxMembers() { return maxMembers; }
    public void setMaxMembers(int max) { this.maxMembers = max; }

    public int getMemberCount() { return members.size(); }

    public void addMember(String uuid, MemberRole role) {
        if (members.size() < maxMembers) {
            members.put(uuid, role);
            shares.put(uuid, 0.0); // New members start with no shares
        }
    }

    public void removeMember(String uuid) {
        members.remove(uuid);
        shares.remove(uuid);
    }

    public MemberRole getMemberRole(String uuid) {
        return members.getOrDefault(uuid, null);
    }

    public void setMemberRole(String uuid, MemberRole role) {
        if (members.containsKey(uuid)) {
            members.put(uuid, role);
        }
    }

    public boolean hasMember(String uuid) {
        return members.containsKey(uuid);
    }

    public Collection<String> getAllMembers() {
        return new ArrayList<>(members.keySet());
    }

    public void setShareOwnership(String uuid, double percentage) {
        if (percentage >= 0 && percentage <= 100) {
            shares.put(uuid, percentage);
        }
    }

    public double getShareOwnership(String uuid) {
        return shares.getOrDefault(uuid, 0.0);
    }

    public Map<String, Double> getAllShares() {
        return new HashMap<>(shares);
    }

    public void distributeDividends(double dividendAmount) {
        for (Map.Entry<String, Double> entry : shares.entrySet()) {
            if (entry.getValue() > 0) {
                double dividendShare = dividendAmount * (entry.getValue() / 100.0);
                // In full implementation, this would go to player bank
            }
        }
    }

    public long getCreatedAt() { return createdAt; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }

    public boolean hasLeader(String uuid) {
        MemberRole role = members.get(uuid);
        return role == MemberRole.CEO || role == MemberRole.CFO || 
               role == MemberRole.SECURITY_CHIEF || role == MemberRole.LOGISTICS_DIRECTOR;
    }

    public String getCEO() {
        for (Map.Entry<String, MemberRole> entry : members.entrySet()) {
            if (entry.getValue() == MemberRole.CEO) {
                return entry.getKey();
            }
        }
        return founderUuid;
    }

    @Override
    public String toString() {
        return String.format("Guild[%d] %s, members=%d, treasury=%.2f, tax=%.1f%%",
                id, name, members.size(), treasury, taxRate * 100);
    }
}
