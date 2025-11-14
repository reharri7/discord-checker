package com.codedevils.discord_checker.member;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.guild.member.update.GenericGuildMemberUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

@Component
@RequiredArgsConstructor
public class GuildMemberSync extends ListenerAdapter {

    private static final Logger log = LoggerFactory.getLogger(GuildMemberSync.class);

    private final JDA jda; // may be null if token missing
    private final GuildMemberService service;
    private final MeterRegistry meterRegistry;

    @Value("${discord.guild-id:}")
    private String targetGuildId;

    private Counter backfillCounter() {
        return Counter.builder("discord.guild.members.backfill.processed")
                .description("Members processed during backfill")
                .tag("guildId", targetGuildId == null ? "" : targetGuildId)
                .register(meterRegistry);
    }

    @PostConstruct
    public void init() {
        if (jda == null) {
            log.warn("JDA is not available; GuildMemberSync will not initialize.");
            return;
        }
        if (targetGuildId == null || targetGuildId.isBlank()) {
            log.warn("discord.guild-id not configured; GuildMemberSync will not run.");
            return;
        }
        jda.addEventListener(this);
        log.info("Starting initial backfill for guild {}", targetGuildId);
        backfill();
    }

    private void backfill() {
        Guild guild = jda.getGuildById(targetGuildId);
        if (guild == null) {
            log.warn("Guild {} not found. Is the bot in the guild?", targetGuildId);
            return;
        }
        Counter counter = backfillCounter();
        guild.loadMembers(member -> {
            service.upsertFrom(member);
            counter.increment();
        });
    }

    @Override
    public void onGuildMemberJoin(@NotNull GuildMemberJoinEvent event) {
        if (!event.getGuild().getId().equals(targetGuildId)) return;
        service.upsertFrom(event.getMember());
    }

    @Override
    public void onGenericGuildMemberUpdate(@NotNull GenericGuildMemberUpdateEvent event) {
        if (!event.getGuild().getId().equals(targetGuildId)) return;
        service.upsertFrom(event.getMember());
    }

    @Override
    public void onGuildMemberRemove(@NotNull GuildMemberRemoveEvent event) {
        if (!event.getGuild().getId().equals(targetGuildId)) return;
        // For now, do nothing or implement soft-delete strategy
        log.info("Member {} left guild {}", event.getUser().getId(), targetGuildId);
    }
}
