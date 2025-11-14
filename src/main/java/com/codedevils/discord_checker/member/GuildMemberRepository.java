package com.codedevils.discord_checker.member;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GuildMemberRepository extends JpaRepository<GuildMember, Long> {
    Optional<GuildMember> findByGuildIdAndDiscordUserId(Long guildId, Long discordUserId);
}
