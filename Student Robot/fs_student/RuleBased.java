package fs_student;

import robocode.ScannedRobotEvent;
import robocode.TeamRobot;
import fs_student.ruleBasedSystem.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;


public class RuleBased extends TeamRobot
{
    // Enemy Variables
    private double distanceToEnemy;
    private double enemyHealth;
    private double enemyBearing;
    private double enemyVelocity;
    private double enemyX;
    private double enemyY;
    private double enemyHeadingRad;
    private double previousEnemyEnergy;
    private double consumedEnergy;
    private boolean foundEnemy = false;


    // Movement variables
    private boolean isNearWall = false;
    private boolean isRunningAway = false;
    private boolean isStrafing = false;

    private double bulletPower = 3;
    private long lastScanTick = -1;
    private final List<Rule> _movementRules = new ArrayList<Rule>();
    private final List<Rule> _shootingRules = new ArrayList<Rule>();
    private final List<Rule> _combatRules = new ArrayList<Rule>();
    private Database database;

    static final double MARGIN = 60;
    static final int STRAFE_FLIP_LENGTH = 25;
    static final double BLIND_MAN_STICK_LENGTH = 80;

    public void run() {
        // Initialization of the robot should be put here
        CreateRules();
        setColors(Color.red,Color.blue,Color.green); // body,gun,radar
        setAdjustRadarForGunTurn(true);
        setAdjustGunForRobotTurn(true);
        // Robot main loop
        while(true) {
            // Replace the next 4 lines with any behavior you would like
            database = buildDatabase();
            ruleBasedIteration(database, _movementRules);
            ruleBasedIteration(database, _shootingRules);
            ruleBasedIteration(database, _combatRules);
            if(!hasRecentScan(1))
            {
                foundEnemy = false;
            }
            execute();
        }
    }

    public Database buildDatabase()
    {
        DataGroup myTank = new DataGroup();
        myTank.identifier = "MyTank";
        myTank.children = new Vector();

        myTank.children.add(new Datum("DistanceToEnemy", distanceToEnemy));
        myTank.children.add(new Datum("HasFoundEnemy", foundEnemy));
        myTank.children.add(new Datum("FinishedMove", getDistanceRemaining() == 0));
        myTank.children.add(new Datum("ApproachingWall", CloseToWall()));

        DataGroup enemyTank = new DataGroup();
        enemyTank.identifier = "EnemyTank";
        enemyTank.children = new Vector();
        enemyTank.children.add(new Datum("Pursuing", enemyPursuing()));

        Database db = new Database();
        db.data = new Vector<DataNode>();
        db.data.add(myTank);
        db.data.add(enemyTank);

        return db;
    }

    void CreateRules()
    {
        Rule AimAndShoot = new Rule(Patterns.HasFoundEnemy(), 0){
            @Override
            public void Action(Databinding databinding)
            {
                Shoot();
            }
        };
        _shootingRules.add(AimAndShoot);

        Rule Search = new Rule(Patterns.NOEnemyFound, 0){
            @Override
            public void Action(Databinding databinding) {Search();}
        };
        _shootingRules.add(Search);

        Rule Move = new Rule(Patterns.FoundEnemyAndMoveFinished(), 1){
            @Override
            public void Action(Databinding databinding) {MoveAwayFromEnemy();}
        };
        _movementRules.add(Move);

        Rule ApproachingWall = new Rule(Patterns.CloseToWallAndFinishedTurn(), 2){
            @Override
            public void Action(Databinding databinding) {TurnAround();}
        };
        _movementRules.add(ApproachingWall);

        final Rule Retreat = new Rule(Patterns.EnemyPursuing(), 3)
        {
            @Override
            public void Action(Databinding databinding) {Retreat();}
        };
        _combatRules.add(Retreat);
    }

    private void ruleBasedIteration(Database db, List<Rule> rules) {
        Rule bestRule = null;
        Databinding bestBinding = null;
        for (int i = 0; i < rules.size(); i++) {
            Rule r = rules.get(i);
            Databinding bindings = new Databinding();
            if (r._ifClause.Matches(db, bindings)) {
                if(bestRule == null || bestRule._priority < r._priority)
                {
                    bestRule = r;
                    bestBinding = bindings;
                }
            }
        }
        if(bestRule != null)
        {
            bestRule.Action(bestBinding);
        }
    }

    public void onScannedRobot(ScannedRobotEvent e) {
        double absoluteBearing = getHeadingRadians() + e.getBearingRadians();
        double radarTurn = robocode.util.Utils.normalRelativeAngle(absoluteBearing - getRadarHeadingRadians());
        setTurnRadarRightRadians(radarTurn * 2);
        distanceToEnemy = e.getDistance();

        // Enemy Position
        enemyX = getX() + Math.sin(absoluteBearing) * distanceToEnemy;
        enemyY = getY() + Math.cos(absoluteBearing) * distanceToEnemy;

        enemyHealth = e.getEnergy();
        enemyBearing = e.getBearing();
        enemyVelocity = e.getVelocity();
        enemyHeadingRad = e.getHeadingRadians();

        foundEnemy = true;
        lastScanTick = getTime();

        consumedEnergy = previousEnemyEnergy - e.getEnergy();
        previousEnemyEnergy = e.getEnergy();
    }


    // Actions
    void Shoot()
    {
        //System.out.println("Aiming");
        double bulletVelocity = 20 - 3 * bulletPower; // gives velocity in pixels / tick (1 power = 17px per tick)

        double t = distanceToEnemy / bulletVelocity;
        double aimX = enemyX + Math.sin(enemyHeadingRad) * enemyVelocity * t;
        double aimY = enemyY + Math.cos(enemyHeadingRad) * enemyVelocity * t;

        double dx = aimX - getX();
        double dy = aimY - getY();
        double dist = Math.hypot(dx, dy);
        t = dist / bulletVelocity;

        aimX = enemyX + Math.sin(enemyHeadingRad) * enemyVelocity * t;
        aimY = enemyY + Math.cos(enemyHeadingRad) * enemyVelocity * t;

        double relativeX = aimX - getX();
        double relativeY = aimY - getY();
        double aimBearing = Math.toDegrees(Math.atan2(relativeX, relativeY));

        double turn = normalizeBearing(aimBearing - getGunHeading()); // Desired - Current = How Far to Turn
        setTurnGunRight(turn);

        if(dist < 200)
        {
            bulletPower = 3;
        }
        else if(dist < 400)
        {
            bulletPower = 2;
        }
        else {
            bulletPower = 1;
        }

        double p = Math.min(bulletPower, Math.max(0.1, getEnergy() / 10));

        if (CanShoot(aimBearing)) {
            System.out.println("Shooting");
            setFire(p);
        }
    }

    void Search()
    {
        setTurnRadarRight(360);
    }

    void MoveAwayFromEnemy()
    {
        System.out.println("Move Away From Enemy" + distanceToEnemy);
        double enemyAngle = getHeading() + enemyBearing;
        double oppositeAngleRad = Math.toRadians(enemyAngle + 180);
        double randomDeg = RandomInRange(-30, 30);
        double randomAway = oppositeAngleRad + Math.toRadians(randomDeg);
        double desiredX;
        double desiredY;

        boolean justFired = consumedEnergy > 0 && consumedEnergy <= 3;

        if(justFired || distanceToEnemy < 200)
        {
            double dir = Math.random() < .5 ? 1.0 : -1.0;
            double strafeAnlge = Math.toRadians(enemyAngle) + dir * (Math.PI / 2.0);
            double strafeDistance = Math.max(200, Math.min(450, distanceToEnemy * 1.2));
            desiredX = getX() + Math.sin(strafeAnlge) * strafeDistance;
            desiredY = getY() + Math.cos(strafeAnlge) * strafeDistance;
        }
        else {
            double dir = Math.random() < .5 ? 1.0 : -1.0;
            double circleAngle = Math.toRadians(enemyAngle) + dir * (Math.PI / 2.0);
            double circleDistance = RandomInRange(300, 500);
            desiredX = getX() + Math.sin(circleAngle) * circleDistance;
            desiredY = getY() + Math.cos(circleAngle) * circleDistance;
        }

        desiredX = Clamp(desiredX, MARGIN, getBattleFieldWidth() - MARGIN);
        desiredY = Clamp(desiredY, MARGIN, getBattleFieldHeight() - MARGIN);

        GoTo(desiredX, desiredY);
    }

    void Retreat()
    {
        System.out.println("Enemy Pursuing!!");
        double awayAngle = Math.toRadians(getHeading() + enemyBearing + 180);
        double strafeOffset = (Math.random() < .5 ? 1 : -1) * Math.PI / 3; // 60 degrees
        double retreatAngle = awayAngle + strafeOffset;
        double retreatDistance = RandomInRange(300, 500);

        double desiredX = getX() + Math.sin(retreatAngle) * retreatDistance;
        double desiredY = getY() + Math.cos(retreatAngle) * retreatDistance;

        GoTo(desiredX, desiredY);
    }

    void TurnAround()
    {
        System.out.println("Turning Around");
        if(Math.random() > .5)
        {
            setTurnRight(90);
        }
        else
        {
            setTurnLeft(90);
        }
        setAhead(BLIND_MAN_STICK_LENGTH);
    }

    // Helpers
    boolean CanShoot(double aimDeg)
    {
        double err = Math.abs(normalizeBearing(aimDeg - getGunHeading()));
        return getGunHeat() == 0 && err < 1.2 && getEnergy() > .2;
    }

    boolean CloseToWall()
    {
        double forward = getHeadingRadians();
        double backward = getHeadingRadians() + Math.PI;
        double left = getHeadingRadians() + Math.PI / 2;
        double right = getHeadingRadians() - Math.PI / 2;

        double[] directions = {
                forward,
                backward,
                left,
                right
        };

        for(double dir : directions)
        {
            double projectedX = getX() + Math.sin(dir) * BLIND_MAN_STICK_LENGTH;
            double projectedY = getY() + Math.cos(dir) * BLIND_MAN_STICK_LENGTH;

            if(projectedX <= 0 || projectedX >= getBattleFieldWidth())
            {
                return true;
            }
            if(projectedY <= 0 || projectedY >= getBattleFieldHeight())
            {
                return true;
            }
        }
        return false;
    }

    double normalizeBearing(double ang)
    {
        while (ang > 180) ang -= 360;
        while (ang < -180) ang += 360;
        return ang;
    }

    boolean enemyPursuing()
    {
        double enemyAngleToMe = Math.atan2(getX() - enemyX, getY() - enemyY );
        double diff = Math.abs(normalizeBearing(Math.toDegrees(enemyHeadingRad - enemyAngleToMe)));
        return enemyVelocity > 0 && diff < 60;
    }

    private boolean hasRecentScan(int maxTime)
    {
        return lastScanTick >= 0 && getTime() - lastScanTick < maxTime;
    }

    void GoTo(double x, double y)
    {
        double deltaX = x - getX();
        double deltaY = y - getY();

        double targetAngle = Math.toDegrees(Math.atan2(deltaX, deltaY));
        double turn = normalizeBearing(targetAngle - getHeading());

        double dist = Math.hypot(deltaX, deltaY);

        if(Math.abs(turn) > 90)
        {
            turn += (turn > 0 ? -180 : 180);
            setTurnRight(turn);
            setBack(dist);
        }
        else
        {
            setTurnRight(turn);
            setAhead(dist);
        }

    }

    double Clamp(double value, double min, double max)
    {
        return Math.max(min, Math.min(max, value));
    }

    double RandomInRange(double min, double max)
    {
        return min + (Math.random() * (max - min));
    }

}
