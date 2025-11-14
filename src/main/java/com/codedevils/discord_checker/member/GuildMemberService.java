package com.codedevils.discord_checker.member;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GuildMemberService {

    private static final Logger log = LoggerFactory.getLogger(GuildMemberService.class);

    private final GuildMemberRepository repository;
    private final MeterRegistry meterRegistry;

    private Counter upsertCounter(String guildId) {
        return Counter.builder("discord.guild.members.upserts")
                .description("Number of guild member upserts")
                .tag("guildId", guildId)
                .register(meterRegistry);
    }

    public GuildMember upsertFrom(Member member) {
        long guildId = member.getGuild().getIdLong();
        User user = member.getUser();

        var entity = repository.findByGuildIdAndDiscordUserId(guildId, user.getIdLong())
                .orElseGet(() -> GuildMember.builder()
                        .guildId(guildId)
                        .discordUserId(user.getIdLong())
                        .build());

        entity.setUsername(user.getName());
        entity.setGlobalName(user.getGlobalName());
        entity.setDisplayName(member.getEffectiveName());
        entity.setDiscriminator(user.getDiscriminator());
        entity.setAvatarUrl(user.getAvatarUrl());
        entity.setBot(user.isBot());

        member.getTimeJoined();
        entity.setJoinedAt(member.getTimeJoined().toInstant().atOffset(ZoneOffset.UTC));
        entity.setPending(member.isPending());
        entity.setCommunicationDisabledUntil(
                member.getTimeOutEnd() == null ? null : member.getTimeOutEnd().toInstant().atOffset(ZoneOffset.UTC)
        );

        String roleIds = member.getRoles().stream()
                .map(r -> Long.toString(r.getIdLong()))
                .collect(Collectors.joining(","));
        entity.setRoleIds(roleIds);

        GuildMember saved = repository.save(entity);
        upsertCounter(Long.toString(guildId)).increment();
        log.debug("Upserted member {} in guild {}", saved.getDiscordUserId(), saved.getGuildId());
        return saved;
    }

    public void bulkUpsert(List<Member> members) {
        for (Member m : members) {
            try {
                upsertFrom(m);
            } catch (Exception e) {
                log.warn("Failed to upsert member {} in guild {}: {}", m.getId(), m.getGuild().getId(), e.toString());
            }
        }
    }
}
