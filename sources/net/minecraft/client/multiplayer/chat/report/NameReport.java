package net.minecraft.client.multiplayer.chat.report;

import com.mojang.authlib.minecraft.report.AbuseReport;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.authlib.minecraft.report.ReportedEntity;
import com.mojang.datafixers.util.Either;
import java.time.Instant;
import java.util.UUID;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.reporting.NameReportScreen;
import net.minecraft.client.multiplayer.chat.report.Report;
import org.apache.commons.lang3.StringUtils;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/chat/report/NameReport.class */
public class NameReport extends Report {
    private final String reportedName;

    private NameReport(final UUID reportId, final Instant createdAt, final UUID reportedProfileId, final String reportedName) {
        super(reportId, createdAt, reportedProfileId);
        this.reportedName = reportedName;
    }

    public String getReportedName() {
        return this.reportedName;
    }

    @Override // net.minecraft.client.multiplayer.chat.report.Report
    public NameReport copy() {
        NameReport result = new NameReport(this.reportId, this.createdAt, this.reportedProfileId, this.reportedName);
        result.comments = this.comments;
        result.attested = this.attested;
        return result;
    }

    @Override // net.minecraft.client.multiplayer.chat.report.Report
    public Screen createScreen(final Screen lastScreen, final ReportingContext context) {
        return new NameReportScreen(lastScreen, context, this);
    }

    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/chat/report/NameReport$Builder.class */
    public static class Builder extends Report.Builder<NameReport> {
        public Builder(final NameReport report, final AbuseReportLimits limits) {
            super(report, limits);
        }

        public Builder(final UUID reportedProfileId, final String reportedName, final AbuseReportLimits limits) {
            super(new NameReport(UUID.randomUUID(), Instant.now(), reportedProfileId, reportedName), limits);
        }

        @Override // net.minecraft.client.multiplayer.chat.report.Report.Builder
        public boolean hasContent() {
            return StringUtils.isNotEmpty(comments());
        }

        @Override // net.minecraft.client.multiplayer.chat.report.Report.Builder
        public Report.CannotBuildReason checkBuildable() {
            if (((NameReport) this.report).comments.length() > this.limits.maxOpinionCommentsLength()) {
                return Report.CannotBuildReason.COMMENT_TOO_LONG;
            }
            return super.checkBuildable();
        }

        @Override // net.minecraft.client.multiplayer.chat.report.Report.Builder
        public Either<Report.Result, Report.CannotBuildReason> build(final ReportingContext reportingContext) {
            Report.CannotBuildReason error = checkBuildable();
            if (error != null) {
                return Either.right(error);
            }
            ReportedEntity reportedEntity = new ReportedEntity(((NameReport) this.report).reportedProfileId);
            AbuseReport abuseReport = AbuseReport.name(((NameReport) this.report).comments, reportedEntity, ((NameReport) this.report).createdAt);
            return Either.left(new Report.Result(((NameReport) this.report).reportId, ReportType.USERNAME, abuseReport));
        }
    }
}
