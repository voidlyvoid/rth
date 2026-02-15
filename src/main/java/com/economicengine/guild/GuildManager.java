package com.economicengine.guild;

import com.economicengine.database.DatabaseManager;
import com.economicengine.config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GuildManager {
    private static final Logger logger = LoggerFactory.getLogger(GuildManager.class);
    private final DatabaseManager databaseManager;
    private final ConfigManager configManager;
    private final Map<Integer, Guild> guilds = new ConcurrentHashMap<>();
    private final Map<String, Integer> guildsByName = new ConcurrentHashMap<>();

    public GuildManager(DatabaseManager databaseManager, ConfigManager configManager) {
        this.databaseManager = databaseManager;
        this.configManager = configManager;
        loadAllGuilds();
    }

    private synchronized void loadAllGuilds() {
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM guilds WHERE archived = FALSE")) {

            while (rs.next()) {
                Guild guild = parseGuild(rs);
                guilds.put(guild.getId(), guild);
                guildsByName.put(guild.getName(), guild.getId());
            }
            logger.info("Loaded " + guilds.size() + " guilds");
        } catch (SQLException e) {
            logger.error("Failed to load guilds", e);
        }
    }

    private void loadGuildMembers(Guild guild) {
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM guild_members WHERE guild_id = ?")) {

            stmt.setInt(1, guild.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String uuid = rs.getString("player_uuid");
                    Guild.MemberRole role = Guild.MemberRole.valueOf(rs.getString("role"));
                    guild.addMember(uuid, role);
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to load members for guild " + guild.getId(), e);
        }
    }

    private Guild parseGuild(ResultSet rs) throws SQLException {
        Guild guild = new Guild(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("founder_uuid")
        );
        guild.addToTreasury(rs.getDouble("treasury"));
        guild.setTaxRate(rs.getDouble("tax_rate"));
        guild.setMaxMembers(rs.getInt("max_members"));
        guild.setArchived(rs.getBoolean("archived"));
        loadGuildMembers(guild);
        return guild;
    }

    public Guild createGuild(String name, String founderUuid) throws Exception {
        if (guildsByName.containsKey(name)) {
            throw new Exception("Guild already exists with that name");
        }

        int newId = guilds.size() + 1;
        Guild guild = new Guild(newId, name, founderUuid);

        String sql = String.format(
            "INSERT INTO guilds (id, name, founder_uuid, treasury, tax_rate, member_count, max_members, created_at) " +
            "VALUES (%d, '%s', '%s', %.2f, %.2f, %d, %d, %d)",
            newId, name, founderUuid, guild.getTreasury(), guild.getTaxRate(), 
            guild.getMemberCount(), guild.getMaxMembers(), guild.getCreatedAt()
        );
        databaseManager.asyncInsert(sql);

        guilds.put(newId, guild);
        guildsByName.put(name, newId);
        logger.info("Created guild: " + name);

        return guild;
    }

    public Guild getGuild(int guildId) {
        return guilds.get(guildId);
    }

    public Guild getGuildByName(String name) {
        Integer guildId = guildsByName.get(name);
        return guildId != null ? guilds.get(guildId) : null;
    }

    public void persistGuild(Guild guild) {
        String sql = String.format(
            "INSERT OR REPLACE INTO guilds " +
            "(id, name, founder_uuid, treasury, tax_rate, member_count, max_members, archived) " +
            "VALUES (%d, '%s', '%s', %.2f, %.2f, %d, %d, %b)",
            guild.getId(), guild.getName(), guild.getFounderUuid(),
            guild.getTreasury(), guild.getTaxRate(), guild.getMemberCount(),
            guild.getMaxMembers(), guild.isArchived()
        );
        databaseManager.asyncInsert(sql);
    }

    public void addGuildMember(Guild guild, String playerUuid, Guild.MemberRole role) {
        if (guild.getMemberCount() < guild.getMaxMembers()) {
            guild.addMember(playerUuid, role);

            String sql = String.format(
                "INSERT OR REPLACE INTO guild_members (guild_id, player_uuid, role, joined_at) " +
                "VALUES (%d, '%s', '%s', %d)",
                guild.getId(), playerUuid, role.toString(), System.currentTimeMillis()
            );
            databaseManager.asyncInsert(sql);
            persistGuild(guild);
        }
    }

    public void removeGuildMember(Guild guild, String playerUuid) {
        guild.removeMember(playerUuid);

        String sql = String.format("DELETE FROM guild_members WHERE guild_id = %d AND player_uuid = '%s'",
                guild.getId(), playerUuid);
        databaseManager.asyncInsert(sql);
        persistGuild(guild);
    }

    public void setMemberRole(Guild guild, String playerUuid, Guild.MemberRole role) {
        guild.setMemberRole(playerUuid, role);

        String sql = String.format(
            "UPDATE guild_members SET role = '%s' WHERE guild_id = %d AND player_uuid = '%s'",
            role.toString(), guild.getId(), playerUuid
        );
        databaseManager.asyncInsert(sql);
        persistGuild(guild);
    }

    public List<Guild> getAllGuilds() {
        return new ArrayList<>(guilds.values());
    }

    public int getGuildCount() {
        return guilds.size();
    }

    public void dissolveGuild(int guildId) {
        Guild guild = guilds.get(guildId);
        if (guild != null) {
            guild.setArchived(true);
            persistGuild(guild);
            guilds.remove(guildId);
            guildsByName.remove(guild.getName());
            logger.info("Guild dissolved: " + guild.getName());
        }
    }

    public List<Guild> getWealthiestGuilds(int limit) {
        return guilds.values().stream()
            .sorted((a, b) -> Double.compare(b.getTreasury(), a.getTreasury()))
            .limit(limit)
            .toList();
    }
}
