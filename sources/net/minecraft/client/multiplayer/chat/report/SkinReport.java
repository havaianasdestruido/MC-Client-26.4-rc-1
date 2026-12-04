package net.minecraft.client.multiplayer.chat.report;

import com.mojang.authlib.minecraft.report.AbuseReport;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.authlib.minecraft.report.ReportedEntity;
import com.mojang.datafixers.util.Either;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.reporting.SkinReportScreen;
import net.minecraft.client.multiplayer.chat.report.Report;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import org.apache.commons.lang3.StringUtils;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/chat/report/SkinReport.class */
public class SkinReport extends Report {
    private final Supplier<PlayerSkin> skinGetter;

    private SkinReport(final UUID reportId, final Instant createdAt, final UUID reportedProfileId, final Supplier<PlayerSkin> skinGetter) {
        super(reportId, createdAt, reportedProfileId);
        this.skinGetter = skinGetter;
    }

    public Supplier<PlayerSkin> getSkinGetter() {
        return this.skinGetter;
    }

    @Override // net.minecraft.client.multiplayer.chat.report.Report
    public SkinReport copy() {
        SkinReport result = new SkinReport(this.reportId, this.createdAt, this.reportedProfileId, this.skinGetter);
        result.comments = this.comments;
        result.reason = this.reason;
        result.attested = this.attested;
        return result;
    }

    @Override // net.minecraft.client.multiplayer.chat.report.Report
    public Screen createScreen(final Screen lastScreen, final ReportingContext context) {
        return new SkinReportScreen(lastScreen, context, this);
    }

    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/chat/report/SkinReport$Builder.class */
    public static class Builder extends Report.Builder<SkinReport> {
        public Builder(final SkinReport report, final AbuseReportLimits limits) {
            super(report, limits);
        }

        public Builder(final UUID reportedProfileId, final Supplier<PlayerSkin> skin, final AbuseReportLimits limits) {
            super(new SkinReport(UUID.randomUUID(), Instant.now(), reportedProfileId, skin), limits);
        }

        @Override // net.minecraft.client.multiplayer.chat.report.Report.Builder
        public boolean hasContent() {
            return StringUtils.isNotEmpty(comments()) || reason() != null;
        }

        @Override // net.minecraft.client.multiplayer.chat.report.Report.Builder
        public Report.CannotBuildReason checkBuildable() {
            if (((SkinReport) this.report).reason == null) {
                return Report.CannotBuildReason.NO_REASON;
            }
            if (((SkinReport) this.report).comments.length() > this.limits.maxOpinionCommentsLength()) {
                return Report.CannotBuildReason.COMMENT_TOO_LONG;
            }
            return super.checkBuildable();
        }

        @Override // net.minecraft.client.multiplayer.chat.report.Report.Builder
        public Either<Report.Result, Report.CannotBuildReason> build(final ReportingContext reportingContext) {
            String str;
            Report.CannotBuildReason error = checkBuildable();
            if (error != null) {
                return Either.right(error);
            }
            String reason = ((ReportReason) Objects.requireNonNull(((SkinReport) this.report).reason)).backendName();
            ReportedEntity reportedEntity = new ReportedEntity(((SkinReport) this.report).reportedProfileId);
            PlayerSkin skin = ((SkinReport) this.report).skinGetter.get();
            ClientAsset.Texture body = skin.body();
            if (body instanceof ClientAsset.DownloadedTexture) {
                ClientAsset.DownloadedTexture downloadedTexture = (ClientAsset.DownloadedTexture) body;
                str = downloadedTexture.url();
            } else {
                str = null;
            }
            String skinUrl = str;
            AbuseReport abuseReport = AbuseReport.skin(((SkinReport) this.report).comments, reason, skinUrl, reportedEntity, ((SkinReport) this.report).createdAt);
            return Either.left(new Report.Result(((SkinReport) this.report).reportId, ReportType.SKIN, abuseReport));
        }
    }
}
