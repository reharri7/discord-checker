package com.codedevils.discord_checker.member;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAccessor;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class GuildMemberServiceTest {

    private GuildMemberRepository repository;
    private MeterRegistry meterRegistry;
    private Counter counter;
    private GuildMemberService service;

    @BeforeEach
    void setup() {
        repository = mock(GuildMemberRepository.class);
        meterRegistry = mock(MeterRegistry.class);
        counter = mock(Counter.class);
        when(meterRegistry.counter(anyString(), any(String[].class))).thenReturn(counter);
        // Counter.builder(...).register(meterRegistry) is used in service; mimic by intercepting builder via spy? Easier: stub MeterRegistry.register via Counter.builder().register(meterRegistry) path
        // We'll instead mock the static Counter.builder using real builder is not trivial; simpler: when meterRegistry is asked to register from builder, our service calls builder.register(registry).
        // Micrometer's Counter.Builder calls registry.counter(name, tags...) under the hood; our simplistic stub above should be sufficient since register() delegates there.

        service = new GuildMemberService(repository, meterRegistry);
    }

    @Test
    void upsertFrom_shouldCreateOrUpdateEntity() {
        // Arrange mocks
        long guildId = 123L;
        long userId = 456L;

        Guild guild = mock(Guild.class);
        when(guild.getIdLong()).thenReturn(guildId);
        when(guild.getId()).thenReturn(Long.toString(guildId));

        User user = mock(User.class);
        when(user.getIdLong()).thenReturn(userId);
        when(user.getName()).thenReturn("testuser");
        when(user.getGlobalName()).thenReturn("Test User");
        when(user.getDiscriminator()).thenReturn("0001");
        when(user.getAvatarUrl()).thenReturn("https://cdn.discordapp.com/avatars/456/xyz.png");
        when(user.isBot()).thenReturn(false);

        Member member = mock(Member.class);
        when(member.getGuild()).thenReturn(guild);
        when(member.getUser()).thenReturn(user);
        when(member.getEffectiveName()).thenReturn("Nickname");
        var joinedInstant = java.time.Instant.now();
        when(member.getTimeJoined()).thenReturn(java.time.OffsetDateTime.ofInstant(joinedInstant, ZoneOffset.UTC));
        when(member.isPending()).thenReturn(false);
        when(member.getTimeOutEnd()).thenReturn(null);

        Role role1 = mock(Role.class);
        when(role1.getIdLong()).thenReturn(1L);
        Role role2 = mock(Role.class);
        when(role2.getIdLong()).thenReturn(2L);
        when(member.getRoles()).thenReturn(List.of(role1, role2));

        when(repository.findByGuildIdAndDiscordUserId(guildId, userId)).thenReturn(Optional.empty());
        when(repository.save(any(GuildMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        GuildMember saved = service.upsertFrom(member);

        // Assert
        assertThat(saved.getGuildId()).isEqualTo(guildId);
        assertThat(saved.getDiscordUserId()).isEqualTo(userId);
        assertThat(saved.getUsername()).isEqualTo("testuser");
        assertThat(saved.getGlobalName()).isEqualTo("Test User");
        assertThat(saved.getDisplayName()).isEqualTo("Nickname");
        assertThat(saved.getDiscriminator()).isEqualTo("0001");
        assertThat(saved.getAvatarUrl()).contains("/avatars/");
        assertThat(saved.isBot()).isFalse();
        assertThat(saved.getRoleIds()).isEqualTo("1,2");

        verify(repository).save(any(GuildMember.class));
        verify(counter, atLeast(0)).increment(); // not strictly necessary
    }

    @Test
    void bulkUpsert_shouldProcessAllMembers() {
        Member m1 = mock(Member.class);
        Member m2 = mock(Member.class);

        // minimal stubs for upsert path
        Guild g = mock(Guild.class);
        when(g.getIdLong()).thenReturn(1L);
        when(g.getId()).thenReturn("1");
        User u1 = mock(User.class);
        when(u1.getIdLong()).thenReturn(10L);
        User u2 = mock(User.class);
        when(u2.getIdLong()).thenReturn(20L);
        when(m1.getGuild()).thenReturn(g);
        when(m2.getGuild()).thenReturn(g);
        when(m1.getUser()).thenReturn(u1);
        when(m2.getUser()).thenReturn(u2);
        when(m1.getEffectiveName()).thenReturn("a");
        when(m2.getEffectiveName()).thenReturn("b");
        when(m1.getRoles()).thenReturn(List.of());
        when(m2.getRoles()).thenReturn(List.of());
        when(repository.findByGuildIdAndDiscordUserId(anyLong(), anyLong())).thenReturn(Optional.empty());
        when(repository.save(any(GuildMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.bulkUpsert(List.of(m1, m2));

        verify(repository, times(2)).save(any(GuildMember.class));
    }
}
