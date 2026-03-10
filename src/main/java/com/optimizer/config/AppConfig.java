package com.optimizer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    private String mode = "demo";
    private Thresholds thresholds = new Thresholds();
    private Scan scan = new Scan();
    private Safety safety = new Safety();

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public Thresholds getThresholds() { return thresholds; }
    public void setThresholds(Thresholds thresholds) { this.thresholds = thresholds; }
    public Scan getScan() { return scan; }
    public void setScan(Scan scan) { this.scan = scan; }
    public Safety getSafety() { return safety; }
    public void setSafety(Safety safety) { this.safety = safety; }

    public boolean isDemoMode() {
        return "demo".equalsIgnoreCase(mode);
    }

    public static class Thresholds {
        private double idleCpuPercent = 5.0;
        private double idleNetworkMbPerDay = 5.0;
        private int awsLookbackDays = 14;
        private int azureLookbackDays = 4;
        private int orphanedVolumeDays = 30;
        private int idleDbConnections = 0;
        private int idleLbRequestsPerWeek = 100;
        private double oversizedUtilizationPercent = 20.0;

        public double getIdleCpuPercent() { return idleCpuPercent; }
        public void setIdleCpuPercent(double v) { this.idleCpuPercent = v; }
        public double getIdleNetworkMbPerDay() { return idleNetworkMbPerDay; }
        public void setIdleNetworkMbPerDay(double v) { this.idleNetworkMbPerDay = v; }
        public int getAwsLookbackDays() { return awsLookbackDays; }
        public void setAwsLookbackDays(int v) { this.awsLookbackDays = v; }
        public int getAzureLookbackDays() { return azureLookbackDays; }
        public void setAzureLookbackDays(int v) { this.azureLookbackDays = v; }
        public int getOrphanedVolumeDays() { return orphanedVolumeDays; }
        public void setOrphanedVolumeDays(int v) { this.orphanedVolumeDays = v; }
        public int getIdleDbConnections() { return idleDbConnections; }
        public void setIdleDbConnections(int v) { this.idleDbConnections = v; }
        public int getIdleLbRequestsPerWeek() { return idleLbRequestsPerWeek; }
        public void setIdleLbRequestsPerWeek(int v) { this.idleLbRequestsPerWeek = v; }
        public double getOversizedUtilizationPercent() { return oversizedUtilizationPercent; }
        public void setOversizedUtilizationPercent(double v) { this.oversizedUtilizationPercent = v; }
    }

    public static class Scan {
        private String scheduleCron = "0 0 6 * * *";
        private boolean enabled = false;

        public String getScheduleCron() { return scheduleCron; }
        public void setScheduleCron(String v) { this.scheduleCron = v; }
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean v) { this.enabled = v; }
    }

    public static class Safety {
        private boolean dryRun = true;
        private boolean skipProduction = true;
        private boolean snapshotBeforeDelete = true;

        public boolean isDryRun() { return dryRun; }
        public void setDryRun(boolean v) { this.dryRun = v; }
        public boolean isSkipProduction() { return skipProduction; }
        public void setSkipProduction(boolean v) { this.skipProduction = v; }
        public boolean isSnapshotBeforeDelete() { return snapshotBeforeDelete; }
        public void setSnapshotBeforeDelete(boolean v) { this.snapshotBeforeDelete = v; }
    }
}
