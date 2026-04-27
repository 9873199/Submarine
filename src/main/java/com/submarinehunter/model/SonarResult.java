package com.submarinehunter.model;

public class SonarResult {
    private Position targetPosition;
    private int distance;
    private SonarHint hint;
    private boolean submarineFound;

    public enum SonarHint {
        BURNING("灼热", 0, 2),
        WARM("温暖", 3, 5),
        COLD("寒冷", 6, 9),
        FREEZING("很冷", 10, Integer.MAX_VALUE);

        private final String displayName;
        private final int minDistance;
        private final int maxDistance;

        SonarHint(String displayName, int minDistance, int maxDistance) {
            this.displayName = displayName;
            this.minDistance = minDistance;
            this.maxDistance = maxDistance;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static SonarHint fromDistance(int distance) {
            for (SonarHint hint : values()) {
                if (distance >= hint.minDistance && distance <= hint.maxDistance) {
                    return hint;
                }
            }
            return FREEZING;
        }
    }

    public SonarResult(Position targetPosition, int distance, boolean submarineFound) {
        this.targetPosition = targetPosition;
        this.distance = distance;
        this.hint = SonarHint.fromDistance(distance);
        this.submarineFound = submarineFound;
    }

    public SonarResult(Position targetPosition, Submarine nearestSubmarine) {
        this.targetPosition = targetPosition;
        if (nearestSubmarine != null) {
            this.distance = targetPosition.chebyshevDistance(nearestSubmarine.getPosition());
            this.hint = SonarHint.fromDistance(distance);
            this.submarineFound = true;
        } else {
            this.distance = -1;
            this.hint = SonarHint.FREEZING;
            this.submarineFound = false;
        }
    }

    public String getMessage() {
        if (!submarineFound) {
            return "声呐未探测到任何目标";
        }
        if (distance == 0) {
            return "目标就在此处！";
        }
        return String.format("距离最近潜艇约 %d 格 - %s", distance, hint.getDisplayName());
    }

    public Position getTargetPosition() {
        return targetPosition;
    }

    public int getDistance() {
        return distance;
    }

    public SonarHint getHint() {
        return hint;
    }

    public boolean isSubmarineFound() {
        return submarineFound;
    }
}
