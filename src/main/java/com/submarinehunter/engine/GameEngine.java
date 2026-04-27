package com.submarinehunter.engine;

import com.submarinehunter.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public class GameEngine {
    public static final int GRID_SIZE = 20;
    public static final double DEPTH_CHARGE_RADIUS = 1.5;
    public static final int FUEL_SUPPLY_AMOUNT = 30;
    public static final int SONAR_SUPPLY_AMOUNT = 5;
    public static final int DEPTH_CHARGE_SUPPLY_AMOUNT = 3;
    public static final int POINTS_PER_SUBMARINE = 100;
    public static final int POINTS_PER_SONAR_LEFT = 5;
    public static final int POINTS_PER_DEPTH_CHARGE_LEFT = 10;

    public enum ExplosionPattern {
        CIRCLE,
        CROSS,
        SQUARE_3X3
    }

    public static final ExplosionPattern DEFAULT_EXPLOSION_PATTERN = ExplosionPattern.SQUARE_3X3;

    private GameState state;
    private Difficulty difficulty;
    private Destroyer destroyer;
    private List<Submarine> submarines;
    private List<Torpedo> torpedoes;
    private List<DepthCharge> depthCharges;
    private List<SupplyShip> supplyShips;
    private List<Position> obstacles;
    private List<SonarResult> sonarHistory;
    private int score;
    private int turn;
    private long lastUpdateNanoTime;
    private static final double NANO_TO_SECONDS = 1_000_000_000.0;
    private static final double TURN_INTERVAL = 1.0;

    private Consumer<GameEngine> onStateChange;
    private Consumer<SonarResult> onSonarUsed;
    private Consumer<DepthCharge> onDepthChargeExploded;
    private Consumer<String> onMessage;
    private final Random random = new Random();

    public GameEngine() {
        this.state = GameState.MENU;
        this.difficulty = Difficulty.MEDIUM;
        this.submarines = new ArrayList<>();
        this.torpedoes = new ArrayList<>();
        this.depthCharges = new ArrayList<>();
        this.supplyShips = new ArrayList<>();
        this.obstacles = new ArrayList<>();
        this.sonarHistory = new ArrayList<>();
        this.score = 0;
        this.turn = 0;
    }

    public void startNewGame(Difficulty difficulty, Level level) {
        this.difficulty = difficulty;
        this.submarines.clear();
        this.torpedoes.clear();
        this.depthCharges.clear();
        this.supplyShips.clear();
        this.obstacles.clear();
        this.sonarHistory.clear();
        this.score = 0;
        this.turn = 0;
        Submarine.resetIdCounter();

        if (level != null) {
            initializeFromLevel(level);
        } else {
            initializeRandomGame();
        }

        this.state = GameState.PLAYING;
        this.lastUpdateNanoTime = System.nanoTime();
        notifyStateChange();
        sendMessage("游戏开始！使用WASD移动，点击格子使用声呐或投掷深水炸弹。");
    }

    private void initializeFromLevel(Level level) {
        Position startPos = level.getPlayerStartPosition();
        if (startPos == null) {
            startPos = new Position(GRID_SIZE / 2, GRID_SIZE / 2);
        }
        this.destroyer = new Destroyer(
                startPos,
                difficulty.getInitialFuel(),
                difficulty.getInitialSonarCount(),
                difficulty.getInitialDepthChargeCount()
        );

        for (Position pos : level.getSubmarinePositions()) {
            submarines.add(new Submarine(pos));
        }

        if (submarines.isEmpty()) {
            spawnRandomSubmarines(difficulty.getInitialSubmarineCount());
        }

        for (Position pos : level.getSupplyShipPositions()) {
            supplyShips.add(new SupplyShip(pos, FUEL_SUPPLY_AMOUNT, SONAR_SUPPLY_AMOUNT, DEPTH_CHARGE_SUPPLY_AMOUNT));
        }

        for (Position pos : level.getObstaclePositions()) {
            obstacles.add(pos);
        }
    }

    private void initializeRandomGame() {
        this.destroyer = new Destroyer(
                GRID_SIZE / 2, GRID_SIZE / 2,
                difficulty.getInitialFuel(),
                difficulty.getInitialSonarCount(),
                difficulty.getInitialDepthChargeCount()
        );

        spawnRandomSubmarines(difficulty.getInitialSubmarineCount());

        if (random.nextDouble() < difficulty.getSupplyShipChance()) {
            spawnRandomSupplyShip();
        }
    }

    private void spawnRandomSubmarines(int count) {
        for (int i = 0; i < count; i++) {
            Position pos;
            do {
                pos = new Position(random.nextInt(GRID_SIZE), random.nextInt(GRID_SIZE));
            } while (isPositionOccupied(pos) ||
                    pos.chebyshevDistance(destroyer.getPosition()) < 5);
            submarines.add(new Submarine(pos));
        }
    }

    private void spawnRandomSupplyShip() {
        Position pos;
        do {
            pos = new Position(random.nextInt(GRID_SIZE), random.nextInt(GRID_SIZE));
        } while (isPositionOccupied(pos));
        supplyShips.add(new SupplyShip(pos, FUEL_SUPPLY_AMOUNT, SONAR_SUPPLY_AMOUNT, DEPTH_CHARGE_SUPPLY_AMOUNT));
    }

    private boolean isPositionOccupied(Position pos) {
        if (destroyer != null && destroyer.getPosition().equals(pos)) return true;
        for (Submarine sub : submarines) {
            if (sub.getPosition().equals(pos)) return true;
        }
        for (SupplyShip ship : supplyShips) {
            if (ship.getPosition().equals(pos)) return true;
        }
        for (Position obstacle : obstacles) {
            if (obstacle.equals(pos)) return true;
        }
        return false;
    }

    public void update(long now) {
        if (state != GameState.PLAYING) return;

        double deltaTime = (now - lastUpdateNanoTime) / NANO_TO_SECONDS;

        updateTorpedoes();
        updateDepthCharges();
        checkSupplyShips();

        if (deltaTime >= TURN_INTERVAL) {
            processTurn(now);
            lastUpdateNanoTime = now;
        }

        checkGameEnd();
    }

    private void processTurn(long currentTime) {
        turn++;

        moveSubmarines();
        submarinesFireTorpedoes(currentTime);

        if (random.nextDouble() < difficulty.getSupplyShipChance() * 0.1) {
            spawnRandomSupplyShip();
        }

        notifyStateChange();
    }

    private void moveSubmarines() {
        for (Submarine submarine : submarines) {
            if (submarine.isDestroyed()) continue;

            if (random.nextDouble() < 0.1) {
                submarine.toggleDive();
            }

            if (random.nextBoolean()) {
                submarine.moveTowards(destroyer.getPosition(), GRID_SIZE);
            } else {
                submarine.moveRandom(GRID_SIZE);
            }
        }
    }

    private void submarinesFireTorpedoes(long currentTime) {
        for (Submarine submarine : submarines) {
            if (submarine.isDestroyed() || submarine.isDiving()) continue;

            if (submarine.canFireTorpedo(difficulty.getTorpedoChance())) {
                Torpedo torpedo = new Torpedo(
                        submarine.getPosition(),
                        destroyer.getPosition(),
                        GRID_SIZE
                );
                torpedoes.add(torpedo);
                submarine.revealTemporarily(currentTime);
                sendMessage("警告！潜艇发射了鱼雷！位置短暂暴露！");
            }
        }
    }

    private void updateTorpedoes() {
        List<Torpedo> toRemove = new ArrayList<>();

        for (Torpedo torpedo : torpedoes) {
            if (!torpedo.isActive()) {
                toRemove.add(torpedo);
                continue;
            }

            torpedo.move();

            if (torpedo.checkCollision(destroyer.getPosition())) {
                destroyer.setDestroyed(true);
                torpedo.setActive(false);
                toRemove.add(torpedo);
                sendMessage("驱逐舰被鱼雷击中！");
            }
        }

        torpedoes.removeAll(toRemove);
    }

    private void updateDepthCharges() {
        List<DepthCharge> toRemove = new ArrayList<>();

        for (DepthCharge depthCharge : depthCharges) {
            depthCharge.updateExplosion();
            if (depthCharge.isExplosionFinished()) {
                toRemove.add(depthCharge);
            }
        }

        depthCharges.removeAll(toRemove);
    }

    private void checkSupplyShips() {
        List<SupplyShip> usedShips = new ArrayList<>();

        for (SupplyShip ship : supplyShips) {
            if (!ship.isUsed() && ship.isInRange(destroyer.getPosition())) {
                ship.applyTo(destroyer);
                usedShips.add(ship);
                sendMessage("已从补给舰获得补给！燃料+%d, 声呐+%d, 深弹+%d"
                        .formatted(FUEL_SUPPLY_AMOUNT, SONAR_SUPPLY_AMOUNT, DEPTH_CHARGE_SUPPLY_AMOUNT));
            }
        }

        supplyShips.removeAll(usedShips);
    }

    public SonarResult useSonar(Position targetPosition) {
        if (state != GameState.PLAYING) return null;
        if (!destroyer.useSonar()) {
            sendMessage("声呐次数不足！");
            return null;
        }

        Submarine nearestSub = findNearestSubmarine(targetPosition);
        SonarResult result = new SonarResult(targetPosition, nearestSub);
        sonarHistory.add(result);

        if (nearestSub != null && !nearestSub.isDiving()) {
            nearestSub.setRevealed(true);
            sendMessage("声呐探测成功！距离最近潜艇约 " + result.getDistance() + " 格 - " + result.getHint().getDisplayName());
        } else {
            sendMessage(result.getMessage());
        }

        if (onSonarUsed != null) {
            onSonarUsed.accept(result);
        }
        notifyStateChange();

        return result;
    }

    private Submarine findNearestSubmarine(Position position) {
        Submarine nearest = null;
        int minDistance = Integer.MAX_VALUE;

        for (Submarine sub : submarines) {
            if (sub.isDestroyed() || sub.isDiving()) continue;

            int distance = position.chebyshevDistance(sub.getPosition());
            if (distance < minDistance) {
                minDistance = distance;
                nearest = sub;
            }
        }

        return nearest;
    }

    public DepthCharge dropDepthCharge(Position targetPosition) {
        if (state != GameState.PLAYING) return null;
        if (!destroyer.useDepthCharge()) {
            sendMessage("深水炸弹不足！");
            return null;
        }

        DepthCharge depthCharge = new DepthCharge(targetPosition, DEPTH_CHARGE_RADIUS);
        depthCharges.add(depthCharge);
        depthCharge.explode();

        int destroyedCount = 0;
        int injuredCount = 0;

        for (Submarine sub : submarines) {
            if (sub.isDestroyed()) continue;

            ExplosionDamage damage = calculateExplosionDamage(targetPosition, sub.getPosition());

            if (damage == ExplosionDamage.NONE) {
                continue;
            }

            sub.setRevealed(true);

            if (sub.isInjured()) {
                sub.setDestroyed(true);
                destroyedCount++;
                score += POINTS_PER_SUBMARINE;
                sendMessage("潜艇 #" + sub.getId() + " 再次受伤，被击沉！+100分");
            } else if (damage == ExplosionDamage.DIRECT_HIT) {
                sub.setDestroyed(true);
                destroyedCount++;
                score += POINTS_PER_SUBMARINE;
                sendMessage("潜艇 #" + sub.getId() + " 被直接命中！+100分");
            } else if (damage == ExplosionDamage.ADJACENT_HIT) {
                double killChance = getAdjacentKillChance();
                if (random.nextDouble() < killChance) {
                    sub.setDestroyed(true);
                    destroyedCount++;
                    score += POINTS_PER_SUBMARINE;
                    sendMessage("潜艇 #" + sub.getId() + " 被波及击沉！+100分");
                } else {
                    sub.setInjured(true);
                    injuredCount++;
                    sendMessage("潜艇 #" + sub.getId() + " 受伤！下次命中即可击沉。");
                }
            }
        }

        if (destroyedCount > 0 || injuredCount > 0) {
            StringBuilder msg = new StringBuilder("深水炸弹爆炸！");
            if (destroyedCount > 0) {
                msg.append(" 击沉 ").append(destroyedCount).append(" 艘");
            }
            if (injuredCount > 0) {
                msg.append(" 击伤 ").append(injuredCount).append(" 艘");
            }
            if (destroyedCount > 0) {
                msg.append(" +").append(destroyedCount * POINTS_PER_SUBMARINE).append("分");
            }
            sendMessage(msg.toString());
        } else {
            sendMessage("深水炸弹爆炸，但未命中任何潜艇。");
        }

        if (onDepthChargeExploded != null) {
            onDepthChargeExploded.accept(depthCharge);
        }
        notifyStateChange();

        return depthCharge;
    }

    private enum ExplosionDamage {
        NONE,
        ADJACENT_HIT,
        DIRECT_HIT
    }

    private ExplosionDamage calculateExplosionDamage(Position target, Position subPos) {
        ExplosionPattern pattern = DEFAULT_EXPLOSION_PATTERN;

        int dx = Math.abs(subPos.getX() - target.getX());
        int dy = Math.abs(subPos.getY() - target.getY());

        if (dx == 0 && dy == 0) {
            return ExplosionDamage.DIRECT_HIT;
        }

        switch (pattern) {
            case SQUARE_3X3:
                if (dx <= 1 && dy <= 1) {
                    return ExplosionDamage.ADJACENT_HIT;
                }
                break;
            case CROSS:
                if ((dx == 0 && dy <= 1) || (dy == 0 && dx <= 1)) {
                    return ExplosionDamage.ADJACENT_HIT;
                }
                break;
            case CIRCLE:
                if (target.euclideanDistance(subPos) <= DEPTH_CHARGE_RADIUS) {
                    return ExplosionDamage.ADJACENT_HIT;
                }
                break;
        }

        return ExplosionDamage.NONE;
    }

    private double getAdjacentKillChance() {
        switch (difficulty) {
            case EASY:
                return 1.0;
            case MEDIUM:
                return 0.75;
            case HARD:
                return 0.5;
            default:
                return 0.75;
        }
    }

    public boolean moveDestroyer(int dx, int dy) {
        if (state != GameState.PLAYING) return false;

        Position newPos = new Position(
                destroyer.getPosition().getX() + dx,
                destroyer.getPosition().getY() + dy
        );

        if (obstacles.contains(newPos)) {
            sendMessage("前方有障碍物，无法通过！");
            return false;
        }

        boolean moved = destroyer.move(dx, dy, GRID_SIZE);
        if (!moved) {
            if (destroyer.getFuel() <= 0) {
                sendMessage("燃料耗尽，无法移动！");
            } else {
                sendMessage("无法移动到边界外！");
            }
        }
        notifyStateChange();
        return moved;
    }

    private void checkGameEnd() {
        long activeSubmarines = submarines.stream()
                .filter(s -> !s.isDestroyed())
                .count();

        if (activeSubmarines == 0) {
            calculateFinalScore();
            state = GameState.VICTORY;
            sendMessage("胜利！所有潜艇已被击沉！最终得分：" + score);
            notifyStateChange();
            return;
        }

        if (destroyer.isDestroyed()) {
            state = GameState.DEFEAT;
            sendMessage("失败！驱逐舰被摧毁！");
            notifyStateChange();
            return;
        }

        if (destroyer.getFuel() <= 0 &&
                destroyer.getSonarCount() <= 0 &&
                destroyer.getDepthChargeCount() <= 0) {
            state = GameState.DEFEAT;
            sendMessage("失败！资源耗尽，无法继续战斗！");
            notifyStateChange();
        }
    }

    private void calculateFinalScore() {
        score += destroyer.getSonarCount() * POINTS_PER_SONAR_LEFT;
        score += destroyer.getDepthChargeCount() * POINTS_PER_DEPTH_CHARGE_LEFT;
    }

    private void notifyStateChange() {
        if (onStateChange != null) {
            onStateChange.accept(this);
        }
    }

    private void sendMessage(String message) {
        if (onMessage != null) {
            onMessage.accept(message);
        }
    }

    public GameState getState() {
        return state;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public Destroyer getDestroyer() {
        return destroyer;
    }

    public List<Submarine> getSubmarines() {
        return submarines;
    }

    public List<Torpedo> getTorpedoes() {
        return torpedoes;
    }

    public List<DepthCharge> getDepthCharges() {
        return depthCharges;
    }

    public List<SupplyShip> getSupplyShips() {
        return supplyShips;
    }

    public List<Position> getObstacles() {
        return obstacles;
    }

    public List<SonarResult> getSonarHistory() {
        return sonarHistory;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTurn() {
        return turn;
    }

    public void setOnStateChange(Consumer<GameEngine> onStateChange) {
        this.onStateChange = onStateChange;
    }

    public void setOnSonarUsed(Consumer<SonarResult> onSonarUsed) {
        this.onSonarUsed = onSonarUsed;
    }

    public void setOnDepthChargeExploded(Consumer<DepthCharge> onDepthChargeExploded) {
        this.onDepthChargeExploded = onDepthChargeExploded;
    }

    public void setOnMessage(Consumer<String> onMessage) {
        this.onMessage = onMessage;
    }
}
