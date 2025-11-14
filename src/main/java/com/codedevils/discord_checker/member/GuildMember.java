package com.codedevils.discord_checker.member;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "guild_member", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"guild_id", "discord_user_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuildMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "guild_id", nullable = false)
    private Long guildId;

    @Column(name = "discord_user_id", nullable = false)
    private Long discordUserId;

    private String username;
    @Column(name = "global_name")
    private String globalName;
    @Column(name = "display_name")
    private String displayName;
    private String discriminator;
    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "joined_at")
    private OffsetDateTime joinedAt;

    @Builder.Default
    private boolean bot = false;

    private Boolean pending;

    @Column(name = "communication_disabled_until")
    private OffsetDateTime communicationDisabledUntil;

    @Column(name = "role_ids")
    private String roleIds;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void prePersist() {
        var now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
