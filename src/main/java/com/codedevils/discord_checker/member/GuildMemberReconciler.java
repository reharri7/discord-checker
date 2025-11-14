package com.codedevils.discord_checker.member;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GuildMemberReconciler {

    private static final Logger log = LoggerFactory.getLogger(GuildMemberReconciler.class);

    private final JDA jda; // may be null if token missing
    private final GuildMemberService service;
    private final MeterRegistry meterRegistry;

    @Value("${discord.guild-id:}")
    private String targetGuildId;

    private Counter reconcileCounter() {
        return Counter.builder("discord.guild.members.reconcile.processed")
                .description("Members processed during scheduled reconcile")
                .tag("guildId", targetGuildId == null ? "" : targetGuildId)
                .register(meterRegistry);
    }

    // Run at 3 AM UTC daily
//    @Scheduled(cron = "0 0 3 * * *", zone = "UTC")
    @Scheduled(cron = "0 */15 * * * *", zone = "UTC")
    public void resync() {
        if (jda == null) {
            log.debug("JDA not available, skipping reconcile");
            return;
        }
        if (targetGuildId == null || targetGuildId.isBlank()) {
            log.debug("discord.guild-id not configured, skipping reconcile");
            return;
        }
        Guild guild = jda.getGuildById(targetGuildId);
        if (guild == null) {
            log.warn("Guild {} not found, skipping reconcile", targetGuildId);
            return;
        }
        Counter counter = reconcileCounter();
        log.info("Starting scheduled reconcile for guild {}", targetGuildId);
        guild.loadMembers(member -> {
            service.upsertFrom(member);
            counter.increment();
        });
    }
}
